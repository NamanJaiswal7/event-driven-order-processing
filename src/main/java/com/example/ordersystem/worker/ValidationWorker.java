package com.example.ordersystem.worker;

import com.example.ordersystem.config.RabbitMQConfig;
import com.example.ordersystem.domain.Order;
import com.example.ordersystem.domain.OrderStatus;
import com.example.ordersystem.event.OrderCreatedEvent;
import com.example.ordersystem.event.OrderValidatedEvent;
import com.example.ordersystem.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class ValidationWorker {

    private final OrderRepository orderRepository;
    private final RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitMQConfig.ORDER_CREATED_QUEUE)
    @Transactional
    public void validateOrder(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent for order: {}", event.getOrderId());

        Order order = orderRepository.findById(event.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.CREATED) {
            log.warn("Order {} is not in CREATED state, retrying...", order.getId());
            throw new RuntimeException("Order not in CREATED state");
        }

        // Simulate validation logic
        boolean isValid = order.getAmount().compareTo(BigDecimal.ZERO) > 0;

        if (isValid) {
            order.setStatus(OrderStatus.VALIDATED);
            log.info("Order {} validated successfully", order.getId());

            OrderValidatedEvent validatedEvent = new OrderValidatedEvent(order.getId(), true, "Validation successful");
            rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EXCHANGE, RabbitMQConfig.ORDER_VALIDATED_ROUTING_KEY,
                    validatedEvent);
        } else {
            order.setStatus(OrderStatus.INVALID);
            log.warn("Order {} validation failed", order.getId());
        }

        orderRepository.save(order);
    }
}
