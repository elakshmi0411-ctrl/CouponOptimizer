
package com.couponoptimizer.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.couponoptimizer.model.Coupon;
import com.couponoptimizer.model.CouponType;

public class DiscountCalculator {

    public BigDecimal calculateDiscount(
            BigDecimal eligibleAmount,
            Coupon coupon) {

        BigDecimal discount;

        if (coupon.getType() == CouponType.FLAT) {

            discount = coupon.getDiscountValue();

        } else {

            BigDecimal percentage = coupon.getDiscountValue();

            discount = eligibleAmount.multiply(percentage)
                    .divide(new BigDecimal("100"), 2,
                            RoundingMode.HALF_UP);
        }

        // Discount cannot exceed the eligible amount
        if (discount.compareTo(eligibleAmount) > 0) {
            discount = eligibleAmount;
        }

        return discount.setScale(2, RoundingMode.HALF_UP);
    }
}
