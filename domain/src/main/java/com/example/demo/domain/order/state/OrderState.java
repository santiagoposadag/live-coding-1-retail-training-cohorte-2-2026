package com.example.demo.domain.order.state;

import com.example.demo.domain.Channel;
import com.example.demo.domain.OrderStatus;

import java.util.Arrays;
import java.util.List;

/** Each status overrides only the actions it allows; every other action is rejected. */
public interface OrderState {
    OrderStatus status();

    default OrderStatus confirm() {
        throw new InvalidTransitionException(status(), OrderAction.CONFIRM);
    }

    default OrderStatus pay() {
        throw new InvalidTransitionException(status(), OrderAction.PAY);
    }

    default OrderStatus dispatch() {
        throw new InvalidTransitionException(status(), OrderAction.DISPATCH);
    }

    default OrderStatus deliver(Channel channel) {
        throw new InvalidTransitionException(status(), OrderAction.DELIVER);
    }

    default OrderStatus cancel() {
        throw new InvalidTransitionException(status(), OrderAction.CANCEL);
    }

    // Asks the transitions themselves, so this list cannot drift from them.
    default List<OrderAction> allowedActions(Channel channel) {
        return Arrays.stream(OrderAction.values())
                .filter(action -> {
                    try {
                        action.apply(this, channel);
                        return true;
                    } catch (InvalidTransitionException exception) {
                        return false;
                    }
                })
                .toList();
    }
}
