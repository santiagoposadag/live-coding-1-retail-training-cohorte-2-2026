package com.example.demo.domain.order.state;

import com.example.demo.domain.OrderStatus;

public class DraftState implements OrderState {
    @Override
    public OrderStatus status() {
        return OrderStatus.DRAFT;
    }

    @Override
    public OrderStatus confirm() {
        return OrderStatus.PENDING_PAYMENT;
    }

    @Override
    public OrderStatus cancel() {
        return OrderStatus.CANCELLED;
    }
}
