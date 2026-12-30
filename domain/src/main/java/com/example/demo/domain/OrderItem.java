package com.example.demo.domain;

import java.math.BigDecimal;

public record OrderItem(Long productId, int quantity, BigDecimal unitPrice) {
}
