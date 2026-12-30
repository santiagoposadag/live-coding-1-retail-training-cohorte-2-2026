package com.example.demo.infrastructure;

import com.example.demo.application.customer.CustomerRepository;
import com.example.demo.application.customer.CustomerService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CustomerServiceConfiguration {
    @Bean
    public CustomerService customerService(CustomerRepository customerRepository) {
        return new CustomerService(customerRepository);
    }
}
