package com.example.demo.application.order;

import com.example.demo.domain.Order;

public interface OrderEventPublisher {
    // The order already carries its new status. A failure to publish must not reach the caller.
    void statusChanged(Order order);
}
