package com.example.demo.infrastructure;

import com.example.demo.application.customer.CustomerRepository;
import com.example.demo.application.order.OrderEventPublisher;
import com.example.demo.application.order.OrderRepository;
import com.example.demo.application.order.OrderService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderServiceConfiguration {
    @Bean
    public OrderService orderService(OrderRepository orderRepository, CustomerRepository customerRepository,
                                     OrderEventPublisher orderEventPublisher) {
        return new OrderService(orderRepository, customerRepository, orderEventPublisher);
    }
}
