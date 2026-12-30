package com.example.demo.consumer;

import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Direct: a message reaches only the queue whose key is exactly the routing key. */
@Component
public class DirectListener {
    private static final String EXCHANGE = "orders.direct";

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue("payments.online"),
            exchange = @Exchange(value = EXCHANGE, type = ExchangeTypes.DIRECT),
            key = "web"))
    public void onlinePayment(Message message) {
        ReceivedMessage.print("direct", message);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue("payments.register"),
            exchange = @Exchange(value = EXCHANGE, type = ExchangeTypes.DIRECT),
            key = "store"))
    public void registerPayment(Message message) {
        ReceivedMessage.print("direct", message);
    }
}
