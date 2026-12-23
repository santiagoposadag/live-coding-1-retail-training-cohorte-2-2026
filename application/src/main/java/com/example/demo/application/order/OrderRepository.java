package com.example.demo.application.order;

import com.example.demo.domain.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    // A null id means a new order. Items are persisted with the order; the returned order carries the id.
    Order save(Order order);

    Optional<Order> findById(Long id);

    List<Order> findByCustomerId(String customerId);
}
