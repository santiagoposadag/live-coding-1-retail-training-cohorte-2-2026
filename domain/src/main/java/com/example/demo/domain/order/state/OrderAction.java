package com.example.demo.domain.order.state;

import com.example.demo.domain.Channel;
import com.example.demo.domain.OrderStatus;

public enum OrderAction {
    CONFIRM, PAY, DISPATCH, DELIVER, CANCEL;

    public OrderStatus apply(OrderState state, Channel channel) {
        return switch (this) {
            case CONFIRM -> state.confirm();
            case PAY -> state.pay();
            case DISPATCH -> state.dispatch();
            case DELIVER -> state.deliver(channel);
            case CANCEL -> state.cancel();
        };
    }
}
