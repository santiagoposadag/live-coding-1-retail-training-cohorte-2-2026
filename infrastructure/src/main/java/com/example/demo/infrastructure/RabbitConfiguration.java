package com.example.demo.infrastructure;

import com.example.demo.infrastructure.drivenadapters.messaging.RabbitOrderEventPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Declares only the exchanges: the queues belong to the consumer that reads them. */
@Configuration
public class RabbitConfiguration {
    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange(RabbitOrderEventPublisher.DIRECT_EXCHANGE);
    }

    @Bean
    public FanoutExchange fanoutExchange() {
        return new FanoutExchange(RabbitOrderEventPublisher.FANOUT_EXCHANGE);
    }

    @Bean
    public TopicExchange topicExchange() {
        return new TopicExchange(RabbitOrderEventPublisher.TOPIC_EXCHANGE);
    }

    @Bean
    public MessageConverter messageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
