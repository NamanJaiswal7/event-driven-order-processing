package com.example.ordersystem.worker;

import com.example.ordersystem.config.RabbitMQConfig;
import com.example.ordersystem.domain.Order;
import com.example.ordersystem.domain.OrderStatus;
import com.example.ordersystem.event.OrderValidatedEvent;
import com.example.ordersystem.event.PaymentProcessedEvent;
import com.example.ordersystem.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentWorker {

    private final OrderRepository orderRepository;
    private final RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitMQConfig.ORDER_VALIDATED_QUEUE)
    @Transactional
    public void processPayment(OrderValidatedEvent event) {
        log.info("Received OrderValidatedEvent for order: {}", event.getOrderId());

        if (!event.isValid()) {
            log.warn("Order {} is invalid, skipping payment", event.getOrderId());
            return;
        }

        Order order = orderRepository.findById(event.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.VALIDATED) {
            throw new RuntimeException("Order " + order.getId() + " is not in VALIDATED state yet");
        }

        // Simulate payment processing
        boolean paymentSuccess = true; // Simplified for demo

        if (paymentSuccess) {
            order.setStatus(OrderStatus.PAID);
            log.info("Payment successful for order {}", order.getId());

            PaymentProcessedEvent paymentEvent = new PaymentProcessedEvent(order.getId(), true,
                    UUID.randomUUID().toString());
            rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EXCHANGE, RabbitMQConfig.PAYMENT_PROCESSED_ROUTING_KEY,
                    paymentEvent);
        } else {
            order.setStatus(OrderStatus.PAYMENT_FAILED);
            log.warn("Payment failed for order {}", order.getId());
        }

        orderRepository.save(order);
    }
}
