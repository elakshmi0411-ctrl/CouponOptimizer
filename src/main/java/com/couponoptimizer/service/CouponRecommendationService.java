
package com.couponoptimizer.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.couponoptimizer.model.CartItem;
import com.couponoptimizer.model.Coupon;
import com.couponoptimizer.model.CouponOption;
import com.couponoptimizer.model.RecommendationResult;
import com.couponoptimizer.calculator.DiscountCalculator;

public class CouponRecommendationService {

    private CouponService couponService;
    private DiscountCalculator discountCalculator;

    public CouponRecommendationService() {
        couponService = new CouponService();
        discountCalculator = new DiscountCalculator();
    }

    public RecommendationResult recommendCoupons(
            List<CartItem> cart,
            List<Coupon> coupons,
            java.time.LocalDate checkoutDate) {

        BigDecimal cartTotal = BigDecimal.ZERO;

        for (CartItem item : cart) {
            cartTotal = cartTotal.add(item.getSubtotal());
        }

        List<CouponOption> options = new ArrayList<>();
        Map<String, String> rejectedCoupons = new HashMap<>();

        for (Coupon coupon : coupons) {

            String validation = couponService.validateCoupon(
                    coupon, cart, checkoutDate);

            if (!validation.equals("Eligible")) {
                rejectedCoupons.put(coupon.getCode(), validation);
                continue;
            }

            BigDecimal eligibleAmount = BigDecimal.ZERO;

            // Calculate amount eligible for this coupon
            if (coupon.getApplicableCategory() == null) {

                eligibleAmount = cartTotal;

            } else {

                for (CartItem item : cart) {

                    if (item.getCategory().equalsIgnoreCase(
                            coupon.getApplicableCategory())) {

                        eligibleAmount = eligibleAmount.add(
                                item.getSubtotal());
                    }
                }
            }

            // Calculate individual coupon discount
            BigDecimal discount = discountCalculator.calculateDiscount(
                    eligibleAmount, coupon);

            BigDecimal finalPayable = cartTotal.subtract(discount);

            CouponOption option = new CouponOption(
                    coupon, discount, finalPayable);

            options.add(option);
        }

        // Display the coupons with highest savings first
        options.sort(
                Comparator.comparing(CouponOption::getDiscount)
                        .reversed());

        return new RecommendationResult(
                options, cartTotal, rejectedCoupons);
    }
}
