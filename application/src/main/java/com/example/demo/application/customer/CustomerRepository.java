package com.example.demo.application.customer;

import com.example.demo.domain.Customer;

import java.util.Optional;

public interface CustomerRepository {
    Optional<Customer> findById(String id);

    Customer save(Customer customer);
}
