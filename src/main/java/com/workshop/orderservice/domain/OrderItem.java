package com.workshop.orderservice.domain;

public record OrderItem(String sku, int quantity, long unitPriceCents) {

    public OrderItem {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("sku must not be blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        if (unitPriceCents < 0) {
            throw new IllegalArgumentException("unitPriceCents must not be negative");
        }
    }

    public long lineTotalCents() {
        return unitPriceCents * quantity;
    }
}
