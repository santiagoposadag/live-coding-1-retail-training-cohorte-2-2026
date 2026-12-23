package com.example.demo.domain.order.state;

import com.example.demo.domain.OrderStatus;

public class CancelledState implements OrderState {
    @Override
    public OrderStatus status() {
        return OrderStatus.CANCELLED;
    }
}
