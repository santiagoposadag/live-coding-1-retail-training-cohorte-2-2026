package com.example.demo.infrastructure.drivenadapters.repository;

import com.example.demo.application.CustomerRepository;
import com.example.demo.domain.Customer;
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
                        new Customer(resultSet.getString("id"), resultSet.getString("name")),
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
        return customer;
    }
}
