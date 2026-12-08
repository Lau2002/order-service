package com.workshop.orderservice.api;

import com.workshop.orderservice.domain.Order;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        String id,
        String customerId,
        List<ItemResponse> items,
        String couponCode,
        long subtotalCents,
        long discountCents,
        long totalCents,
        Instant createdAt) {

    public record ItemResponse(String sku, int quantity, long unitPriceCents, long lineTotalCents) {}

    public static OrderResponse from(Order order) {
        List<ItemResponse> items = order.items().stream()
                .map(item -> new ItemResponse(
                        item.sku(), item.quantity(), item.unitPriceCents(), item.lineTotalCents()))
                .toList();

        return new OrderResponse(
                order.id(),
                order.customerId(),
                items,
                order.couponCode(),
                order.subtotalCents(),
                order.discountCents(),
                order.totalCents(),
                order.createdAt());
    }
}
