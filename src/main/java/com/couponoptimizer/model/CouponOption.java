
package com.couponoptimizer.model;

import java.math.BigDecimal;

public class CouponOption {

    private Coupon coupon;
    private BigDecimal discount;
    private BigDecimal finalPayable;

    public CouponOption(Coupon coupon, BigDecimal discount,
                        BigDecimal finalPayable) {
        this.coupon = coupon;
        this.discount = discount;
        this.finalPayable = finalPayable;
    }

    public Coupon getCoupon() {
        return coupon;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public BigDecimal getFinalPayable() {
        return finalPayable;
    }
}
