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

## Open tasks

`./mvnw test` currently fails. There are two independent pieces of work; task 2
does not depend on task 1. See [TODO.md](TODO.md) for the backlog, or the
issues: [#1](https://gitlab.dell.com/Laura_Skorupski/order-service/-/issues/1),
[#2](https://gitlab.dell.com/Laura_Skorupski/order-service/-/issues/2).

### Task 1 — implement the discount calculation

`VolumeDiscountPolicy.discountCentsFor(...)` throws
`UnsupportedOperationException`. Because `OrderService` calls it on every order
creation, a large part of the suite errors out.

**Goal: implement the discount rules so `VolumeDiscountPolicyTest`,
`OrderServiceTest` and `OrderControllerTest` pass.**

#### Discount rules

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

### Task 2 — build order cancellation

Orders have no lifecycle at all today: nothing tracks whether an order is still
open, and there is no way to cancel one. `OrderCancellationTest` describes the
expected behaviour and fails because the feature does not exist yet (the create
response has no `status`, and `POST /api/orders/{id}/cancel` returns `404`).

**Goal: design and implement the feature so `OrderCancellationTest` passes.**
Nothing is stubbed out for you here — decide yourself what to add to the domain,
service and API layers.

Expected behaviour:

1. Every order has a status; a freshly created order is `NEW`.
2. `POST /api/orders/{id}/cancel` cancels the order and returns `200` with the
   updated order (`status` = `CANCELLED`). The change must be visible on
   subsequent `GET /api/orders/{id}` calls.
3. Cancelling an order that is already `CANCELLED` returns `409 Conflict` with an
   `{"error": "..."}` body.
4. Cancelling an unknown id returns `404`.

Hints: `ApiExceptionHandler` is where HTTP status codes are mapped,
`OrderResponse` is what gets serialised, and `Order` is an immutable record — so
"changing" an order means producing a new one and saving it.

### Definition of done

- `./mvnw test` passes (25/25)
- No changes to the existing tests
- Money stays in integer cents; no `double`/`float` arithmetic

### Stretch goals (if there's time)

- Make the tiers and the coupon configurable via `application.properties`
- Add a second `DiscountPolicy` implementation and select it with a Spring profile
- Return a `400` with a readable payload for an expired/invalid coupon instead of ignoring it
