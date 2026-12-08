package com.workshop.orderservice.discount;

public interface DiscountPolicy {

    /**
     * Calculates the discount, in cents, for a given order subtotal and optional coupon code.
     *
     * @param subtotalCents order subtotal in cents, never negative
     * @param couponCode    coupon code supplied by the customer, may be {@code null} or blank
     * @return discount in cents, between {@code 0} and {@code subtotalCents} (inclusive)
     */
    long discountCentsFor(long subtotalCents, String couponCode);
}
