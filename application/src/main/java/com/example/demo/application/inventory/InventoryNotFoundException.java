package com.example.demo.application.inventory;

public class InventoryNotFoundException extends RuntimeException {
    public InventoryNotFoundException(Long productId) {
        super("No inventory for product " + productId);
    }
}
