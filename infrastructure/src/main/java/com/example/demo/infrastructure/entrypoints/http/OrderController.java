package com.example.demo.infrastructure.entrypoints.http;

import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Stub endpoints: they only print their input. */
@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {
    enum Channel {
        WEB, STORE
    }

    record CreateOrderRequest(String customerId, Channel channel) {
    }

    record OrderItemRequest(Long productId, Integer quantity) {
    }

    record UpdateItemsRequest(List<OrderItemRequest> items) {
    }

    @PostMapping
    public void create(@RequestBody CreateOrderRequest request) {
        System.out.println("POST /api/orders body=" + request);
    }

    @PutMapping("/{id}/items")
    public void updateItems(@PathVariable Long id, @RequestBody UpdateItemsRequest request) {
        System.out.println("PUT /api/orders/{id}/items id=" + id + " body=" + request);
    }

    // Any other action does not match the route, so it is answered with 404.
    @PostMapping("/{id}/{action:confirm|pay|dispatch|deliver|cancel}")
    public void applyAction(@PathVariable Long id, @PathVariable String action) {
        System.out.println("POST /api/orders/{id}/{action} id=" + id + " action=" + action);
    }

    @GetMapping("/{id}")
    public void findById(@PathVariable Long id) {
        System.out.println("GET /api/orders/{id} id=" + id);
    }

    @GetMapping
    public void findByCustomer(@RequestParam String customerId) {
        System.out.println("GET /api/orders?customerId= customerId=" + customerId);
    }
}
