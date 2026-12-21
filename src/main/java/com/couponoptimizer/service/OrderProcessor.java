package com.couponoptimizer.service;




import java.math.BigDecimal;
import java.util.List;

import com.couponoptimizer.model.CartItem;
import com.couponoptimizer.model.CouponOption;

public class OrderProcessor {

    // Calculate original cart total
    public BigDecimal calculateCartTotal(List<CartItem> items) {

        if (items == null) {
            throw new IllegalArgumentException(
                    "Cart items cannot be null");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : items) {
            total = total.add(item.getSubtotal());
        }

        return total;
    }

    // Calculate discount
    public BigDecimal calculateDiscount(CouponOption option) {

        if (option == null) {
            return BigDecimal.ZERO;
        }

        return option.getDiscount();
    }

    // Calculate final payable amount
    public BigDecimal calculateFinalPayable(
            BigDecimal cartTotal,
            CouponOption option) {

        if (cartTotal == null ||
                cartTotal.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Invalid cart total");
        }

        if (option == null) {
            return cartTotal;
        }

        return option.getFinalPayable();
    }

    // Get applied coupon code
    public String getCouponCode(CouponOption option) {

        if (option == null) {
            return "No coupon applied";
        }

        return option.getCoupon().getCode();
    }
}

