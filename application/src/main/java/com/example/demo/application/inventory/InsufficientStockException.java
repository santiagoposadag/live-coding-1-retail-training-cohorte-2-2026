package com.example.demo.application.inventory;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Long productId, int quantity) {
        super("Not enough available stock of product " + productId + " to reserve " + quantity);
    }
}
