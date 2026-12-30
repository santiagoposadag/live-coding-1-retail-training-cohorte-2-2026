package com.example.demo.infrastructure.drivenadapters.messaging;

import com.example.demo.application.order.OrderEventPublisher;
import com.example.demo.domain.Channel;
import com.example.demo.domain.Order;
import com.example.demo.domain.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class RabbitOrderEventPublisher implements OrderEventPublisher {
    public static final String DIRECT_EXCHANGE = "orders.direct";
    public static final String FANOUT_EXCHANGE = "orders.fanout";
    public static final String TOPIC_EXCHANGE = "orders.topic";

    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitOrderEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    // The JSON contract with the consumers, independent of the domain record.
    record OrderMessage(Long orderId, String customerId, Channel channel, OrderStatus status) {
    }

    public RabbitOrderEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void statusChanged(Order order) {
        OrderMessage message = new OrderMessage(order.id(), order.customerId(), order.channel(), order.status());
        String channel = order.channel().name().toLowerCase(Locale.ROOT);
        String status = order.status().name().toLowerCase(Locale.ROOT);

        try {
            // Direct: the payment goes to the one queue that handles this channel.
            if (order.status() == OrderStatus.PENDING_PAYMENT) {
                rabbitTemplate.convertAndSend(DIRECT_EXCHANGE, channel, message);
            }
            // Fanout: every queue is told about the payment, so there is no routing key.
            if (order.status() == OrderStatus.PAID) {
                rabbitTemplate.convertAndSend(FANOUT_EXCHANGE, "", message);
            }
            // Topic: every change is published and each queue filters by pattern.
            rabbitTemplate.convertAndSend(TOPIC_EXCHANGE, "order." + channel + "." + status, message);
        } catch (AmqpException exception) {
            // The status is already stored, so the message is lost but the request still succeeds.
            LOGGER.error("Could not publish {}", message, exception);
        }
    }
}
