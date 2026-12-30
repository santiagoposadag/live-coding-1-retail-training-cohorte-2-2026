package com.example.demo.consumer;

import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Fanout: every queue gets its own copy, so the bindings need no key. */
@Component
public class FanoutListener {
    private static final String EXCHANGE = "orders.fanout";

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue("points"),
            exchange = @Exchange(value = EXCHANGE, type = ExchangeTypes.FANOUT)))
    public void points(Message message) {
        ReceivedMessage.print("fanout", message);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue("notifications"),
            exchange = @Exchange(value = EXCHANGE, type = ExchangeTypes.FANOUT)))
    public void notifications(Message message) {
        ReceivedMessage.print("fanout", message);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue("billing"),
            exchange = @Exchange(value = EXCHANGE, type = ExchangeTypes.FANOUT)))
    public void billing(Message message) {
        ReceivedMessage.print("fanout", message);
    }
}
