package com.example.demo.application.inventory;

import com.example.demo.domain.Inventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InventoryServiceTest {
    private static final Long PRODUCT = 1L;
    private static final Long UNKNOWN = 99L;

    private final InMemoryInventoryRepository repository = new InMemoryInventoryRepository();
    private final InventoryService service = new InventoryService(repository);

    @BeforeEach
    void stockTenUnitsWithFourReserved() {
        repository.create(PRODUCT, 10);
        repository.reserve(PRODUCT, 4);
    }

    @Test
    void findsStockByProductId() {
        assertEquals(new Inventory(PRODUCT, 10, 4), service.findByProductId(PRODUCT));
    }

    @Test
    void findingStockOfUnknownProductFails() {
        assertThrows(InventoryNotFoundException.class, () -> service.findByProductId(UNKNOWN));
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 25})
    void setsOnHandNotBelowReserved(int onHand) {
        service.setOnHand(PRODUCT, onHand);

        assertStock(onHand, 4);
    }

    @Test
    void rejectsNegativeOnHand() {
        assertThrows(IllegalArgumentException.class, () -> service.setOnHand(PRODUCT, -1));

        assertStock(10, 4);
    }

    @Test
    void rejectsOnHandBelowReserved() {
        assertThrows(IllegalArgumentException.class, () -> service.setOnHand(PRODUCT, 3));

        assertStock(10, 4);
    }

    @Test
    void settingOnHandOfUnknownProductFails() {
        assertThrows(InventoryNotFoundException.class, () -> service.setOnHand(UNKNOWN, 5));

        assertEquals(Optional.empty(), repository.findByProductId(UNKNOWN));
    }

    @Test
    void reservesUpToTheAvailableQuantity() {
        service.reserve(PRODUCT, 6);

        assertStock(10, 10);
    }

    @Test
    void reservingMoreThanAvailableFails() {
        assertThrows(InsufficientStockException.class, () -> service.reserve(PRODUCT, 7));

        assertStock(10, 4);
    }

    @Test
    void reservingUnknownProductFails() {
        assertThrows(InventoryNotFoundException.class, () -> service.reserve(UNKNOWN, 1));
    }

    @Test
    void successfulReserveDoesNotReadStock() {
        service.reserve(PRODUCT, 1);

        assertEquals(0, repository.reads);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveReserve(int quantity) {
        assertThrows(IllegalArgumentException.class, () -> service.reserve(PRODUCT, quantity));

        assertStock(10, 4);
    }

    @Test
    void releasesReservedUnits() {
        service.release(PRODUCT, 3);

        assertStock(10, 1);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveRelease(int quantity) {
        assertThrows(IllegalArgumentException.class, () -> service.release(PRODUCT, quantity));

        assertStock(10, 4);
    }

    @Test
    void deductsReservedUnitsFromStock() {
        service.deduct(PRODUCT, 3);

        assertStock(7, 1);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveDeduct(int quantity) {
        assertThrows(IllegalArgumentException.class, () -> service.deduct(PRODUCT, quantity));

        assertStock(10, 4);
    }

    private void assertStock(int onHand, int reserved) {
        assertEquals(Optional.of(new Inventory(PRODUCT, onHand, reserved)), repository.findByProductId(PRODUCT));
    }

    private static class InMemoryInventoryRepository implements InventoryRepository {
        private final Map<Long, Inventory> stock = new HashMap<>();
        private int reads;

        @Override
        public Optional<Inventory> findByProductId(Long productId) {
            reads++;
            return Optional.ofNullable(stock.get(productId));
        }

        @Override
        public void create(Long productId, int onHand) {
            stock.put(productId, new Inventory(productId, onHand, 0));
        }

        @Override
        public boolean updateOnHand(Long productId, int onHand) {
            Inventory current = stock.get(productId);
            if (current == null || onHand < current.reserved()) {
                return false;
            }
            stock.put(productId, new Inventory(productId, onHand, current.reserved()));
            return true;
        }

        @Override
        public boolean reserve(Long productId, int quantity) {
            Inventory current = stock.get(productId);
            if (current == null || current.available() < quantity) {
                return false;
            }
            stock.put(productId, new Inventory(productId, current.onHand(), current.reserved() + quantity));
            return true;
        }

        @Override
        public void release(Long productId, int quantity) {
            stock.computeIfPresent(productId, (id, current) ->
                    new Inventory(id, current.onHand(), current.reserved() - quantity));
        }

        @Override
        public void deduct(Long productId, int quantity) {
            stock.computeIfPresent(productId, (id, current) ->
                    new Inventory(id, current.onHand() - quantity, current.reserved() - quantity));
        }
    }
}
