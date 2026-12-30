package com.example.demo.application.order;

import com.example.demo.application.customer.CustomerNotFoundException;
import com.example.demo.application.customer.CustomerRepository;
import com.example.demo.domain.Channel;
import com.example.demo.domain.Customer;
import com.example.demo.domain.CustomerLevel;
import com.example.demo.domain.Order;
import com.example.demo.domain.OrderStatus;
import com.example.demo.domain.order.state.InvalidTransitionException;
import com.example.demo.domain.order.state.OrderAction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderServiceTest {
    private static final String CUSTOMER = "42";
    private static final String UNKNOWN = "99";

    private final InMemoryOrderRepository orders = new InMemoryOrderRepository();
    private final List<Order> published = new ArrayList<>();
    private final OrderService service = new OrderService(orders, new InMemoryCustomerRepository(), published::add);

    @ParameterizedTest
    @EnumSource(Channel.class)
    void createsAnEmptyDraftOrder(Channel channel) {
        Order order = service.create(CUSTOMER, channel);

        assertNotNull(order.id());
        assertEquals(CUSTOMER, order.customerId());
        assertEquals(channel, order.channel());
        assertEquals(OrderStatus.DRAFT, order.status());
        assertEquals(BigDecimal.ZERO, order.total());
        assertNotNull(order.createdAt());
        assertEquals(List.of(), order.items());
    }

    @Test
    void creatingAnOrderForAnUnknownCustomerFails() {
        assertThrows(CustomerNotFoundException.class, () -> service.create(UNKNOWN, Channel.WEB));

        assertTrue(orders.stored.isEmpty());
    }

    @Test
    void findsAnOrderById() {
        Order order = service.create(CUSTOMER, Channel.WEB);

        assertEquals(order, service.findById(order.id()));
    }

    @Test
    void findingAnUnknownOrderFails() {
        assertThrows(OrderNotFoundException.class, () -> service.findById(7L));
    }

    @Test
    void listsTheOrdersOfACustomer() {
        Order first = service.create(CUSTOMER, Channel.WEB);
        Order second = service.create(CUSTOMER, Channel.STORE);

        assertEquals(List.of(first, second), service.findByCustomerId(CUSTOMER));
    }

    @Test
    void listingOrdersOfAnUnknownCustomerFails() {
        assertThrows(CustomerNotFoundException.class, () -> service.findByCustomerId(UNKNOWN));
    }

    @Test
    void appliesAnActionAndStoresTheNewStatus() {
        Order order = service.create(CUSTOMER, Channel.WEB);

        Order confirmed = service.apply(order.id(), OrderAction.CONFIRM);

        assertEquals(OrderStatus.PENDING_PAYMENT, confirmed.status());
        assertEquals(confirmed, service.findById(order.id()));
        assertEquals(List.of(confirmed), published);
    }

    @Test
    void rejectsAnActionTheStatusDoesNotAllow() {
        Order order = service.create(CUSTOMER, Channel.WEB);

        assertThrows(InvalidTransitionException.class, () -> service.apply(order.id(), OrderAction.PAY));

        assertEquals(OrderStatus.DRAFT, service.findById(order.id()).status());
        assertTrue(published.isEmpty());
    }

    @Test
    void failsWhenTheStatusChangedMeanwhile() {
        Order order = service.create(CUSTOMER, Channel.WEB);
        orders.concurrentStatus = OrderStatus.CANCELLED;

        assertThrows(InvalidTransitionException.class, () -> service.apply(order.id(), OrderAction.CONFIRM));

        assertEquals(OrderStatus.CANCELLED, service.findById(order.id()).status());
        assertTrue(published.isEmpty());
    }

    @Test
    void applyingAnActionToAnUnknownOrderFails() {
        assertThrows(OrderNotFoundException.class, () -> service.apply(7L, OrderAction.CONFIRM));
    }

    private static class InMemoryOrderRepository implements OrderRepository {
        private final List<Order> stored = new ArrayList<>();
        // When set, another request wins the race just before the next status update.
        private OrderStatus concurrentStatus;

        @Override
        public Order save(Order order) {
            Order saved = new Order(stored.size() + 1L, order.customerId(), order.channel(), order.status(),
                    order.total(), order.createdAt(), order.items());
            stored.add(saved);
            return saved;
        }

        @Override
        public Optional<Order> findById(Long id) {
            return stored.stream().filter(order -> order.id().equals(id)).findFirst();
        }

        @Override
        public List<Order> findByCustomerId(String customerId) {
            return stored.stream().filter(order -> order.customerId().equals(customerId)).toList();
        }

        @Override
        public boolean updateStatus(Long id, OrderStatus expected, OrderStatus next) {
            if (concurrentStatus != null) {
                replaceStatus(id, concurrentStatus);
                concurrentStatus = null;
            }
            if (findById(id).orElseThrow().status() != expected) {
                return false;
            }
            replaceStatus(id, next);
            return true;
        }

        private void replaceStatus(Long id, OrderStatus status) {
            Order order = findById(id).orElseThrow();
            stored.set(stored.indexOf(order), new Order(order.id(), order.customerId(), order.channel(), status,
                    order.total(), order.createdAt(), order.items()));
        }
    }

    private static class InMemoryCustomerRepository implements CustomerRepository {
        @Override
        public Optional<Customer> findById(String id) {
            return CUSTOMER.equals(id)
                    ? Optional.of(new Customer(CUSTOMER, "Ada Lovelace", CustomerLevel.BRONZE))
                    : Optional.empty();
        }

        @Override
        public Customer save(Customer customer) {
            throw new UnsupportedOperationException();
        }
    }
}
