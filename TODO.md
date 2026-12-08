# TODO / Backlog

`./mvnw test` is red on purpose: **25 tests, 21 failing** (17 errors + 4 failures).
Each open item below has a matching issue with the full specification.

## Open

- [ ] **Task 1 — implement the order discount calculation**
      ([#1](https://gitlab.dell.com/Laura_Skorupski/order-service/-/issues/1))
      `VolumeDiscountPolicy.discountCentsFor(...)` throws `UnsupportedOperationException`.
      Volume tiers (5% / 10%), HALF_UP rounding, the `WORKSHOP10` coupon and the
      cap at subtotal are specified in the issue and in the README.
      Fails: `VolumeDiscountPolicyTest` (13), `OrderServiceTest` (3), `OrderControllerTest` (1).

- [ ] **Task 2 — build order cancellation**
      ([#2](https://gitlab.dell.com/Laura_Skorupski/order-service/-/issues/2))
      No order status, no `POST /api/orders/{id}/cancel`. Nothing is stubbed out:
      the change spans the domain, service and API layers.
      Fails: `OrderCancellationTest` (4).

The two tasks are independent — `OrderCancellationTest` injects a no-op
`DiscountPolicy`, so task 2 does not need task 1 to be finished first.

## Done

- [x] Order creation, retrieval and listing (`POST`/`GET /api/orders`)
- [x] Request validation and `404` / `400` error mapping
- [x] In-memory repository, pricing wired through `DiscountPolicy`

## Icebox (stretch goals)

- [ ] Make the discount tiers and the coupon configurable via `application.properties`
- [ ] Add a second `DiscountPolicy` implementation, selected by a Spring profile
- [ ] Reject invalid/expired coupons with a `400` instead of silently ignoring them
- [ ] Replace the in-memory repository with a real datastore
- [ ] Add a CI pipeline (`.gitlab-ci.yml`) running `./mvnw verify`

## Working agreement for this workshop

- Pick up an issue, branch off `main` (`git switch -c task-1-discounts`), open an MR
- Do not modify the existing tests — they are the specification
- Money is always integer cents (`long`); no `double`/`float` arithmetic
- Definition of done: `./mvnw test` green (25/25)
