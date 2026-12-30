package com.example.demo.infrastructure.entrypoints.http;

import java.math.BigDecimal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Stub endpoints: they only print their input. */
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductController {
    record CreateProductRequest(String name, BigDecimal price, Integer onHand) {
    }

    record UpdateInventoryRequest(Integer onHand) {
    }

    @GetMapping
    public void findAll() {
        System.out.println("GET /api/products");
    }

    @PostMapping
    public void create(@RequestBody CreateProductRequest request) {
        System.out.println("POST /api/products body=" + request);
    }

    @PutMapping("/{id}/inventory")
    public void updateInventory(@PathVariable Long id, @RequestBody UpdateInventoryRequest request) {
        System.out.println("PUT /api/products/{id}/inventory id=" + id + " body=" + request);
    }
}
