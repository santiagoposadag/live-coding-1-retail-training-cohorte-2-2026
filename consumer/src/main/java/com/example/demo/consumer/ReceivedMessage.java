package com.example.demo.consumer;

import org.springframework.amqp.core.Message;

import java.nio.charset.StandardCharsets;

final class ReceivedMessage {
    private ReceivedMessage() {
    }

    // The body is printed as received, so any message published by hand can be read too.
    static void print(String type, Message message) {
        System.out.println("[" + type + "] queue=" + message.getMessageProperties().getConsumerQueue()
                + " key=" + message.getMessageProperties().getReceivedRoutingKey()
                + " body=" + new String(message.getBody(), StandardCharsets.UTF_8));
    }
}
