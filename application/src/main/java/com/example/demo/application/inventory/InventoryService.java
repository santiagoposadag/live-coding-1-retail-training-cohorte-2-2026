package com.example.demo.application.inventory;

import com.example.demo.domain.Inventory;

public class InventoryService {
    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public Inventory findByProductId(Long productId) {
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException(productId));
    }

    public void setOnHand(Long productId, int onHand) {
        if (onHand < 0) {
            throw new IllegalArgumentException("On hand quantity must not be negative: " + onHand);
        }
        if (!inventoryRepository.updateOnHand(productId, onHand)) {
            findByProductId(productId);
            throw new IllegalArgumentException("On hand quantity is below the reserved quantity: " + onHand);
        }
    }

    public void reserve(Long productId, int quantity) {
        requirePositive(quantity);
        if (!inventoryRepository.reserve(productId, quantity)) {
            findByProductId(productId);
            throw new InsufficientStockException(productId, quantity);
        }
    }

    public void release(Long productId, int quantity) {
        requirePositive(quantity);
        inventoryRepository.release(productId, quantity);
    }

    public void deduct(Long productId, int quantity) {
        requirePositive(quantity);
        inventoryRepository.deduct(productId, quantity);
    }

    private static void requirePositive(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        }
    }
}
