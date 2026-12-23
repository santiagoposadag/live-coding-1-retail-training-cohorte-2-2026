package com.example.demo.domain.order.state;

import com.example.demo.domain.Channel;
import com.example.demo.domain.OrderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Map;

import static com.example.demo.domain.order.state.OrderAction.CANCEL;
import static com.example.demo.domain.order.state.OrderAction.CONFIRM;
import static com.example.demo.domain.order.state.OrderAction.DELIVER;
import static com.example.demo.domain.order.state.OrderAction.DISPATCH;
import static com.example.demo.domain.order.state.OrderAction.PAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderStateTest {
    private static final Map<OrderStatus, Map<OrderAction, OrderStatus>> WEB_TRANSITIONS = Map.of(
            OrderStatus.DRAFT, Map.of(CONFIRM, OrderStatus.PENDING_PAYMENT, CANCEL, OrderStatus.CANCELLED),
            OrderStatus.PENDING_PAYMENT, Map.of(PAY, OrderStatus.PAID, CANCEL, OrderStatus.CANCELLED),
            OrderStatus.PAID, Map.of(DISPATCH, OrderStatus.DISPATCHED),
            OrderStatus.DISPATCHED, Map.of(DELIVER, OrderStatus.DELIVERED),
            OrderStatus.DELIVERED, Map.of(),
            OrderStatus.CANCELLED, Map.of());

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void eachStatusHasItsState(OrderStatus status) {
        assertEquals(status, OrderStates.of(status).status());
    }

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void webOrdersFollowOnlyTheAllowedTransitions(OrderStatus status) {
        assertTransitions(status, Channel.WEB, WEB_TRANSITIONS.get(status));
    }

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void storeOrdersCanAlsoBeDeliveredOnceTheyArePaid(OrderStatus status) {
        Map<OrderAction, OrderStatus> expected = status == OrderStatus.PAID
                ? Map.of(DISPATCH, OrderStatus.DISPATCHED, DELIVER, OrderStatus.DELIVERED)
                : WEB_TRANSITIONS.get(status);

        assertTransitions(status, Channel.STORE, expected);
    }

    @Test
    void listsTheAllowedActionsForTheChannel() {
        OrderState paid = OrderStates.of(OrderStatus.PAID);

        assertEquals(List.of(DISPATCH), paid.allowedActions(Channel.WEB));
        assertEquals(List.of(DISPATCH, DELIVER), paid.allowedActions(Channel.STORE));
        assertEquals(List.of(), OrderStates.of(OrderStatus.CANCELLED).allowedActions(Channel.WEB));
    }

    private static void assertTransitions(OrderStatus status, Channel channel,
                                          Map<OrderAction, OrderStatus> expected) {
        OrderState state = OrderStates.of(status);
        for (OrderAction action : OrderAction.values()) {
            if (expected.containsKey(action)) {
                assertEquals(expected.get(action), action.apply(state, channel), action.name());
            } else {
                assertThrows(InvalidTransitionException.class, () -> action.apply(state, channel), action.name());
            }
        }
    }
}
