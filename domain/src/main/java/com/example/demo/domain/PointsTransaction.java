package com.example.demo.domain;

import java.time.Instant;

public record PointsTransaction(Long id, String customerId, Long orderId, int points, Instant createdAt) {
}
