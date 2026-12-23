package com.example.demo.domain;

public record Inventory(Long productId, int onHand, int reserved) {
    public int available() {
        return onHand - reserved;
    }
}
