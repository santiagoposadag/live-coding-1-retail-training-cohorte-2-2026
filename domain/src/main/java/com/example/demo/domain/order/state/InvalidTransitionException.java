package com.example.demo.domain.order.state;

import com.example.demo.domain.OrderStatus;

import java.util.Locale;

public class InvalidTransitionException extends RuntimeException {
    public InvalidTransitionException(OrderStatus status, OrderAction action) {
        super("Cannot " + action.name().toLowerCase(Locale.ROOT) + " an order in status " + status);
    }

    // Another request changed the status between reading the order and writing it.
    public InvalidTransitionException(Long orderId, OrderStatus expected) {
        super("Order " + orderId + " is no longer in status " + expected);
    }
}
