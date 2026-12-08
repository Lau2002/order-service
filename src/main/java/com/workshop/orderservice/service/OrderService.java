package com.workshop.orderservice.service;

import com.workshop.orderservice.api.CreateOrderRequest;
import com.workshop.orderservice.discount.DiscountPolicy;
import com.workshop.orderservice.domain.Order;
import com.workshop.orderservice.domain.OrderItem;
import com.workshop.orderservice.repository.OrderRepository;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final DiscountPolicy discountPolicy;
    private final Clock clock;

    public OrderService(OrderRepository repository, DiscountPolicy discountPolicy, Clock clock) {
        this.repository = repository;
        this.discountPolicy = discountPolicy;
        this.clock = clock;
    }

    public Order createOrder(CreateOrderRequest request) {
        List<OrderItem> items = request.items().stream()
                .map(item -> new OrderItem(item.sku(), item.quantity(), item.unitPriceCents()))
                .toList();

        long subtotal = items.stream().mapToLong(OrderItem::lineTotalCents).sum();
        long discount = discountPolicy.discountCentsFor(subtotal, request.couponCode());

        Order order = new Order(
                UUID.randomUUID().toString(),
                request.customerId(),
                items,
                request.couponCode(),
                subtotal,
                discount,
                subtotal - discount,
                clock.instant());

        return repository.save(order);
    }

    public Order getOrder(String id) {
        return repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    public List<Order> listOrders() {
        return repository.findAll();
    }
}
