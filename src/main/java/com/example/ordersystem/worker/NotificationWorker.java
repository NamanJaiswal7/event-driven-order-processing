package com.example.ordersystem.worker;

import com.example.ordersystem.event.OrderValidatedEvent;
import com.example.ordersystem.event.PaymentProcessedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RabbitListener(queues = "notification.queue")
public class NotificationWorker {

    @org.springframework.amqp.rabbit.annotation.RabbitHandler
    public void handleOrderValidated(OrderValidatedEvent event) {
        if (!event.isValid()) {
            log.info("Sending notification: Order {} validation failed. Reason: {}", event.getOrderId(),
                    event.getReason());
        }
    }

    @org.springframework.amqp.rabbit.annotation.RabbitHandler
    public void handlePaymentProcessed(PaymentProcessedEvent event) {
        if (event.isSuccessful()) {
            log.info("Sending notification: Order {} payment successful. TxId: {}", event.getOrderId(),
                    event.getTransactionId());
        } else {
            log.info("Sending notification: Order {} payment failed.", event.getOrderId());
        }
    }
}
