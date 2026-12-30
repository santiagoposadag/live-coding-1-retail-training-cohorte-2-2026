package com.example.demo.domain.order.state;

import com.example.demo.domain.Channel;
import com.example.demo.domain.OrderStatus;

public class PaidState implements OrderState {
    @Override
    public OrderStatus status() {
        return OrderStatus.PAID;
    }

    @Override
    public OrderStatus dispatch() {
        return OrderStatus.DISPATCHED;
    }

    // In a store the customer takes the goods, so there is nothing to dispatch.
    @Override
    public OrderStatus deliver(Channel channel) {
        return channel == Channel.STORE ? OrderStatus.DELIVERED : OrderState.super.deliver(channel);
    }
}
