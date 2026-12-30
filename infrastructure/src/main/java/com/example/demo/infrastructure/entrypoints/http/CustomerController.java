package com.example.demo.infrastructure.entrypoints.http;

import com.example.demo.application.customer.CustomerService;
import com.example.demo.domain.Customer;
import com.example.demo.domain.CustomerLevel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:5173")
public class CustomerController {
    private final CustomerService customerService;

    record CreateCustomerRequest(String id, String name) {
    }

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/{id}")
    public Customer findById(@PathVariable String id) {
        System.out.println("GET /api/customers/{id} id=" + id);
        return customerService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/points")
    public void findPoints(@PathVariable String id) {
        System.out.println("GET /api/customers/{id}/points id=" + id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Customer create(@RequestBody CreateCustomerRequest request) {
        System.out.println("POST /api/customers body=" + request);
        return customerService.save(new Customer(request.id(), request.name(), CustomerLevel.BRONZE));
    }
}
