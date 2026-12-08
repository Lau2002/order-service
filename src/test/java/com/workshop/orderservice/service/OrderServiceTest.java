package com.workshop.orderservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.workshop.orderservice.api.CreateOrderRequest;
import com.workshop.orderservice.api.CreateOrderRequest.ItemRequest;
import com.workshop.orderservice.discount.VolumeDiscountPolicy;
import com.workshop.orderservice.domain.Order;
import com.workshop.orderservice.repository.InMemoryOrderRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderServiceTest {

    private static final Instant NOW = Instant.parse("2024-05-01T10:15:30Z");

    private final OrderService service = new OrderService(
            new InMemoryOrderRepository(),
            new VolumeDiscountPolicy(),
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void createsOrderWithSubtotalDiscountAndTotal() {
        Order order = service.createOrder(new CreateOrderRequest(
                "cust-1",
                List.of(new ItemRequest("SKU-1", 2, 7500), new ItemRequest("SKU-2", 1, 5000)),
                null));

        assertThat(order.subtotalCents()).isEqualTo(20000);
        assertThat(order.discountCents()).isEqualTo(1000);
        assertThat(order.totalCents()).isEqualTo(19000);
        assertThat(order.createdAt()).isEqualTo(NOW);
        assertThat(order.id()).isNotBlank();
    }

    @Test
    void appliesCouponOnTopOfVolumeDiscount() {
        Order order = service.createOrder(new CreateOrderRequest(
                "cust-2", List.of(new ItemRequest("SKU-1", 10, 9000)), "WORKSHOP10"));

        assertThat(order.subtotalCents()).isEqualTo(90000);
        assertThat(order.discountCents()).isEqualTo(10000);
        assertThat(order.totalCents()).isEqualTo(80000);
    }

    @Test
    void storedOrderCanBeRetrieved() {
        Order created = service.createOrder(new CreateOrderRequest(
                "cust-3", List.of(new ItemRequest("SKU-9", 1, 2500)), null));

        assertThat(service.getOrder(created.id())).isEqualTo(created);
        assertThat(service.listOrders()).containsExactly(created);
    }

    @Test
    void unknownOrderIsReported() {
        assertThatThrownBy(() -> service.getOrder("does-not-exist"))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void rejectsNonPositiveQuantity() {
        assertThatThrownBy(() -> service.createOrder(new CreateOrderRequest(
                        "cust-4", List.of(new ItemRequest("SKU-1", 0, 1000)), null)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
