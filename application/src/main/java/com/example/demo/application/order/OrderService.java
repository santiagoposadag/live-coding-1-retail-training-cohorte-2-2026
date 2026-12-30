package com.example.demo.application.order;

import com.example.demo.application.customer.CustomerNotFoundException;
import com.example.demo.application.customer.CustomerRepository;
import com.example.demo.domain.Channel;
import com.example.demo.domain.Order;
import com.example.demo.domain.OrderStatus;
import com.example.demo.domain.order.state.InvalidTransitionException;
import com.example.demo.domain.order.state.OrderAction;
import com.example.demo.domain.order.state.OrderStates;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class OrderService {
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final OrderEventPublisher orderEventPublisher;

    public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository,
                        OrderEventPublisher orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    public Order create(String customerId, Channel channel) {
        requireCustomer(customerId);
        // The database keeps microseconds, so the returned order matches the stored one.
        Instant createdAt = Instant.now().truncatedTo(ChronoUnit.MICROS);
        return orderRepository.save(
                new Order(null, customerId, channel, OrderStatus.DRAFT, BigDecimal.ZERO, createdAt, List.of()));
    }

    public Order findById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    public List<Order> findByCustomerId(String customerId) {
        requireCustomer(customerId);
        return orderRepository.findByCustomerId(customerId);
    }

    public Order apply(Long orderId, OrderAction action) {
        Order order = findById(orderId);
        OrderStatus next = action.apply(OrderStates.of(order.status()), order.channel());
        if (!orderRepository.updateStatus(orderId, order.status(), next)) {
            throw new InvalidTransitionException(orderId, order.status());
        }
        Order updated = new Order(order.id(), order.customerId(), order.channel(), next, order.total(),
                order.createdAt(), order.items());
        orderEventPublisher.statusChanged(updated);
        return updated;
    }

    private void requireCustomer(String customerId) {
        if (customerRepository.findById(customerId).isEmpty()) {
            throw new CustomerNotFoundException(customerId);
        }
    }
}
