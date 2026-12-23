package com.example.demo.domain.order.state;

import com.example.demo.domain.OrderStatus;

public final class OrderStates {
    private OrderStates() {
    }

    public static OrderState of(OrderStatus status) {
        return switch (status) {
            case DRAFT -> new DraftState();
            case PENDING_PAYMENT -> new PendingPaymentState();
            case PAID -> new PaidState();
            case DISPATCHED -> new DispatchedState();
            case DELIVERED -> new DeliveredState();
            case CANCELLED -> new CancelledState();
        };
    }
}
