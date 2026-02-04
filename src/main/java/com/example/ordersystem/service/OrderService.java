package com.example.ordersystem.service;

import com.example.ordersystem.config.RabbitMQConfig;
import com.example.ordersystem.domain.Order;
import com.example.ordersystem.domain.OrderStatus;
import com.example.ordersystem.dto.OrderRequest;
import com.example.ordersystem.event.OrderCreatedEvent;
import com.example.ordersystem.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public Order createOrder(OrderRequest request) {
        log.info("Creating order for user: {}", request.userId());
        Order order = Order.builder()
                .userId(request.userId())
                .productId(request.productId())
                .amount(request.amount())
                .status(OrderStatus.CREATED)
                .build();

        Order savedOrder = orderRepository.save(order);

        OrderCreatedEvent event = new OrderCreatedEvent(savedOrder.getId(), savedOrder.getUserId(),
                savedOrder.getProductId());

        log.info("Publishing OrderCreatedEvent for order: {}", savedOrder.getId());
        rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EXCHANGE, RabbitMQConfig.ORDER_CREATED_ROUTING_KEY, event);

        return savedOrder;
    }
}
