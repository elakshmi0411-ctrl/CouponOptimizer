
package com.couponoptimizer.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.couponoptimizer.model.CartItem;
import com.couponoptimizer.model.Coupon;

public class CouponService {

    public String validateCoupon(
            Coupon coupon,
            List<CartItem> cart,
            LocalDate checkoutDate) {

        // Calculate total cart value
        BigDecimal cartTotal = BigDecimal.ZERO;

        for (CartItem item : cart) {
            cartTotal = cartTotal.add(item.getSubtotal());
        }

        // Check minimum purchase condition
        if (cartTotal.compareTo(coupon.getMinimumPurchase()) < 0) {
            return "Rejected: Minimum purchase amount not reached";
        }

        // Check coupon start date
        if (coupon.getStartDate() != null
                && checkoutDate.isBefore(coupon.getStartDate())) {
            return "Rejected: Coupon is not active yet";
        }

        // Check coupon expiry date
        if (coupon.getExpiryDate() != null
                && checkoutDate.isAfter(coupon.getExpiryDate())) {
            return "Rejected: Coupon has expired";
        }

        // Check category eligibility
        String category = coupon.getApplicableCategory();

        if (category != null) {

            boolean categoryExists = false;

            for (CartItem item : cart) {
                if (category.equalsIgnoreCase(item.getCategory())) {
                    categoryExists = true;
                    break;
                }
            }

            if (!categoryExists) {
                return "Rejected: No eligible category items in cart";
            }
        }

        return "Eligible";
    }
}
