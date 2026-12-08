package com.workshop.orderservice.domain;

import java.time.Instant;
import java.util.List;

public record Order(
        String id,
        String customerId,
        List<OrderItem> items,
        String couponCode,
        long subtotalCents,
        long discountCents,
        long totalCents,
        Instant createdAt) {

    public List<OrderItem> items() {
        return List.copyOf(items);
    }
}
