package com.example.demo.infrastructure.drivenadapters.repository;

import com.example.demo.application.order.OrderRepository;
import com.example.demo.domain.Channel;
import com.example.demo.domain.Order;
import com.example.demo.domain.OrderStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

@Repository
public class PostgresOrderRepository implements OrderRepository {
    private static final String SELECT =
            "SELECT id, customer_id, channel, status, total, created_at FROM customer_order";

    // Items are not persisted yet, so every order is read without them.
    private static final RowMapper<Order> ORDER = (resultSet, rowNumber) -> new Order(
            resultSet.getLong("id"),
            resultSet.getString("customer_id"),
            Channel.valueOf(resultSet.getString("channel")),
            OrderStatus.valueOf(resultSet.getString("status")),
            resultSet.getBigDecimal("total"),
            resultSet.getObject("created_at", OffsetDateTime.class).toInstant(),
            List.of());

    private final JdbcTemplate jdbcTemplate;

    public PostgresOrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Order save(Order order) {
        if (order.id() != null) {
            throw new UnsupportedOperationException("Updating an order is not supported yet");
        }
        Long id = jdbcTemplate.queryForObject(
                """
                INSERT INTO customer_order (customer_id, channel, status, total, created_at)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """,
                Long.class,
                order.customerId(),
                order.channel().name(),
                order.status().name(),
                order.total(),
                order.createdAt().atOffset(ZoneOffset.UTC)
        );
        return new Order(id, order.customerId(), order.channel(), order.status(), order.total(),
                order.createdAt(), order.items());
    }

    @Override
    public Optional<Order> findById(Long id) {
        return jdbcTemplate.query(SELECT + " WHERE id = ?", ORDER, id).stream().findFirst();
    }

    @Override
    public List<Order> findByCustomerId(String customerId) {
        return jdbcTemplate.query(SELECT + " WHERE customer_id = ? ORDER BY id", ORDER, customerId);
    }

    @Override
    public boolean updateStatus(Long id, OrderStatus expected, OrderStatus next) {
        return jdbcTemplate.update(
                "UPDATE customer_order SET status = ? WHERE id = ? AND status = ?",
                next.name(), id, expected.name()) == 1;
    }
}
