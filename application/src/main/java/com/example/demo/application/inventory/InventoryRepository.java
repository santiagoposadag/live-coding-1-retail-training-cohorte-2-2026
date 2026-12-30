package com.example.demo.application.inventory;

import com.example.demo.domain.Inventory;

import java.util.Optional;

public interface InventoryRepository {
    Optional<Inventory> findByProductId(Long productId);

    void create(Long productId, int onHand);

    // Returns false, changing nothing, when onHand is below the reserved quantity.
    boolean updateOnHand(Long productId, int onHand);

    // Must check and reserve in one atomic operation, so two channels cannot sell the same unit.
    // Returns false, changing nothing, when the available quantity is below the requested one.
    boolean reserve(Long productId, int quantity);

    // Gives back reserved units: reserved -= quantity.
    void release(Long productId, int quantity);

    // Removes reserved units from stock: onHand -= quantity and reserved -= quantity.
    void deduct(Long productId, int quantity);
}
