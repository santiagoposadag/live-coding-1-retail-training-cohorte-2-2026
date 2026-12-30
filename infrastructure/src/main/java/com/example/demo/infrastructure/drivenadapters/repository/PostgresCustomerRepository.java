package com.example.demo.infrastructure.drivenadapters.repository;

import com.example.demo.application.customer.CustomerRepository;
import com.example.demo.domain.Customer;
import com.example.demo.domain.CustomerLevel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PostgresCustomerRepository implements CustomerRepository {
    private final JdbcTemplate jdbcTemplate;

    public PostgresCustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Customer> findById(String id) {
        return jdbcTemplate.query(
                "SELECT id, name FROM customer WHERE id = ?",
                (resultSet, rowNumber) ->
                        new Customer(resultSet.getString("id"), resultSet.getString("name"), CustomerLevel.BRONZE),
                id
        ).stream().findFirst();
    }

    @Override
    public Customer save(Customer customer) {
        jdbcTemplate.update(
                """
                INSERT INTO customer (id, name) VALUES (?, ?)
                ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name
                """,
                customer.id(),
                customer.name()
        );
        return new Customer(customer.id(), customer.name(), CustomerLevel.BRONZE);
    }
}
