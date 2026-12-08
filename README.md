# order-service (workshop project)

A small Spring Boot REST API for creating and reading orders. It is intentionally
**unfinished**: the discount calculation is a stub, so part of the test suite fails.

## Stack

- Java 21, Spring Boot 4.2.0 (Spring MVC + Bean Validation)
- Maven (via the bundled `./mvnw` wrapper)
- JUnit 5 + AssertJ + MockMvc
- In-memory repository, no database required

## Running

```bash
./mvnw spring-boot:run        # http://localhost:8080
./mvnw test                   # currently FAILS (see below)
```

```bash
curl -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"cust-1","items":[{"sku":"SKU-1","quantity":4,"unitPriceCents":15000}],"couponCode":"WORKSHOP10"}'
```

## API

| Method | Path               | Description                          |
| ------ | ------------------ | ------------------------------------ |
| POST   | `/api/orders`      | Create an order, returns `201`       |
| GET    | `/api/orders/{id}` | Fetch one order, `404` if unknown    |
| GET    | `/api/orders`      | List all orders                      |

All money values are integer **cents** (`long`), never floating point.

## Layout

```
src/main/java/com/workshop/orderservice/
  api/          controller, request/response records, exception handler
  discount/     DiscountPolicy interface + VolumeDiscountPolicy  <-- unfinished
  domain/       Order, OrderItem
  repository/   OrderRepository + in-memory implementation
  service/      OrderService (subtotal -> discount -> total)
```

## The open task

`VolumeDiscountPolicy.discountCentsFor(...)` throws
`UnsupportedOperationException`. Because `OrderService` calls it on every order
creation, `./mvnw test` fails with 17 errors out of 21 tests.

**Goal: implement the discount rules so the whole suite is green.**

### Discount rules

1. Volume tier applied to the subtotal:
   - `subtotal >= 50000` cents -> 10%
   - `subtotal >= 10000` cents -> 5%
   - otherwise -> 0%
2. Percentages are rounded **HALF_UP** to the nearest cent
   (e.g. subtotal `12345` -> `617`, not `616`).
3. Coupon `WORKSHOP10` (case-insensitive) grants an extra **flat 1000 cents**
   off, applied on top of the volume tier. Unknown, blank or missing coupons are
   ignored.
4. The total discount is capped at the subtotal, so the order total is never
   negative.

### Definition of done

- `./mvnw test` passes (21/21)
- No changes to the existing tests
- Money stays in integer cents; no `double`/`float` arithmetic

### Stretch goals (if there's time)

- Make the tiers and the coupon configurable via `application.properties`
- Add a second `DiscountPolicy` implementation and select it with a Spring profile
- Return a `400` with a readable payload for an expired/invalid coupon instead of ignoring it
