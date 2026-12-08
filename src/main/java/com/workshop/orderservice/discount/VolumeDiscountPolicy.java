package com.workshop.orderservice.discount;

import org.springframework.stereotype.Component;

/**
 * Pricing rules agreed with the business team (see README, "Discount rules"):
 *
 * <ol>
 *   <li>Volume tier applied to the subtotal:
 *       <ul>
 *         <li>subtotal &gt;= 50000 cents -&gt; 10%</li>
 *         <li>subtotal &gt;= 10000 cents -&gt; 5%</li>
 *         <li>otherwise -&gt; 0%</li>
 *       </ul>
 *   </li>
 *   <li>Percentages are rounded HALF_UP to the nearest cent.</li>
 *   <li>Coupon {@code WORKSHOP10} (case-insensitive) grants an extra flat 1000 cents off,
 *       applied on top of the volume tier. Unknown, blank or {@code null} coupons are ignored.</li>
 *   <li>The total discount is capped at the subtotal, so the order total never goes negative.</li>
 * </ol>
 */
@Component
public class VolumeDiscountPolicy implements DiscountPolicy {

    public static final String WORKSHOP_COUPON = "WORKSHOP10";

    @Override
    public long discountCentsFor(long subtotalCents, String couponCode) {
        // TODO(workshop): implement the discount rules documented above.
        // The unit tests in VolumeDiscountPolicyTest describe the expected behaviour.
        throw new UnsupportedOperationException("Discount calculation is not implemented yet");
    }
}
