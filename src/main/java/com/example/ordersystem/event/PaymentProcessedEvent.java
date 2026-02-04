package com.example.ordersystem.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentProcessedEvent implements Serializable {
    private Long orderId;
    private boolean isSuccessful;
    private String transactionId;
}
