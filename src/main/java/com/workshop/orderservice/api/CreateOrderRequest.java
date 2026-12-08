package com.workshop.orderservice.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.List;

public record CreateOrderRequest(
        @NotBlank String customerId,
        @NotEmpty @Valid List<ItemRequest> items,
        String couponCode) {

    public record ItemRequest(
            @NotBlank String sku,
            @Positive int quantity,
            @PositiveOrZero long unitPriceCents) {}
}
