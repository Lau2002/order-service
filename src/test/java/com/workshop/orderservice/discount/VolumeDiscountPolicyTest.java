package com.workshop.orderservice.discount;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;

class VolumeDiscountPolicyTest {

    private final VolumeDiscountPolicy policy = new VolumeDiscountPolicy();

    @ParameterizedTest
    @CsvSource({
        "0, 0",
        "9999, 0",
        "10000, 500",
        "12345, 617",
        "49999, 2500",
        "50000, 5000",
        "123456, 12346"
    })
    void appliesVolumeTierWithoutCoupon(long subtotalCents, long expectedDiscountCents) {
        assertThat(policy.discountCentsFor(subtotalCents, null)).isEqualTo(expectedDiscountCents);
    }

    @Test
    void workshopCouponAddsFlatDiscountOnTopOfVolumeTier() {
        assertThat(policy.discountCentsFor(20000, "WORKSHOP10")).isEqualTo(2000);
    }

    @Test
    void couponCodeIsCaseInsensitive() {
        assertThat(policy.discountCentsFor(20000, "workshop10")).isEqualTo(2000);
    }

    @Test
    void unknownCouponIsIgnored() {
        assertThat(policy.discountCentsFor(20000, "NOT-A-COUPON")).isEqualTo(1000);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void missingCouponIsIgnored(String couponCode) {
        assertThat(policy.discountCentsFor(20000, couponCode)).isEqualTo(1000);
    }

    @Test
    void discountIsCappedAtSubtotal() {
        assertThat(policy.discountCentsFor(500, "WORKSHOP10")).isEqualTo(500);
    }
}
