package com.example.demo.domain.order.state;

import com.example.demo.domain.OrderStatus;

public class PendingPaymentState implements OrderState {
    @Override
    public OrderStatus status() {
        return OrderStatus.PENDING_PAYMENT;
    }

    @Override
    public OrderStatus pay() {
        return OrderStatus.PAID;
    }

    @Override
    public OrderStatus cancel() {
        return OrderStatus.CANCELLED;
    }
}
