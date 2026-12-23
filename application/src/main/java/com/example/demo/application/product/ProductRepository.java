package com.example.demo.application.product;

import com.example.demo.domain.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    List<Product> findAll();

    Optional<Product> findById(Long id);

    // A null id means a new product; the returned product carries the assigned id.
    Product save(Product product);
}
