
package com.couponoptimizer.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class RecommendationResult {

    private List<CouponOption> couponOptions;
    private BigDecimal cartTotal;
    private Map<String, String> rejectedCoupons;

    public RecommendationResult(
            List<CouponOption> couponOptions,
            BigDecimal cartTotal,
            Map<String, String> rejectedCoupons) {

        this.couponOptions = couponOptions;
        this.cartTotal = cartTotal;
        this.rejectedCoupons = rejectedCoupons;
    }

    public List<CouponOption> getCouponOptions() {
        return couponOptions;
    }

    public BigDecimal getCartTotal() {
        return cartTotal;
    }

    public Map<String, String> getRejectedCoupons() {
        return rejectedCoupons;
    }
}
