package com.example.demo.domain.order.state;

import com.example.demo.domain.OrderStatus;

public class DeliveredState implements OrderState {
    @Override
    public OrderStatus status() {
        return OrderStatus.DELIVERED;
    }
}
