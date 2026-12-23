package com.example.demo.domain.order.state;

import com.example.demo.domain.Channel;
import com.example.demo.domain.OrderStatus;

public class DispatchedState implements OrderState {
    @Override
    public OrderStatus status() {
        return OrderStatus.DISPATCHED;
    }

    @Override
    public OrderStatus deliver(Channel channel) {
        return OrderStatus.DELIVERED;
    }
}
