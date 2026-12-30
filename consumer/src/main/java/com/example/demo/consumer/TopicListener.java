package com.example.demo.consumer;

import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Topic: each queue chooses its messages with a pattern over order.{channel}.{status}.
 * "*" matches exactly one word and "#" matches zero or more.
 */
@Component
public class TopicListener {
    private static final String EXCHANGE = "orders.topic";

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue("audit"),
            exchange = @Exchange(value = EXCHANGE, type = ExchangeTypes.TOPIC),
            key = "order.#"))
    public void audit(Message message) {
        ReceivedMessage.print("topic", message);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue("web-orders"),
            exchange = @Exchange(value = EXCHANGE, type = ExchangeTypes.TOPIC),
            key = "order.web.*"))
    public void webOrders(Message message) {
        ReceivedMessage.print("topic", message);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue("cancellations"),
            exchange = @Exchange(value = EXCHANGE, type = ExchangeTypes.TOPIC),
            key = "order.*.cancelled"))
    public void cancellations(Message message) {
        ReceivedMessage.print("topic", message);
    }
}
