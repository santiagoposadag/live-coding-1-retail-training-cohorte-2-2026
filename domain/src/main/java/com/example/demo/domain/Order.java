package com.example.demo.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record Order(Long id, String customerId, Channel channel, OrderStatus status, BigDecimal total,
                    Instant createdAt, List<OrderItem> items) {
}
