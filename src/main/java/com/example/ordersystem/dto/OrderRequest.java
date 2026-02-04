package com.example.ordersystem.dto;

import java.math.BigDecimal;

public record OrderRequest(String userId, String productId, BigDecimal amount) {
}
