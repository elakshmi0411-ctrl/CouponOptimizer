
package com.couponoptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.couponoptimizer.model.CartItem;
import com.couponoptimizer.model.Coupon;
import com.couponoptimizer.model.CouponType;
import com.couponoptimizer.model.CouponOption;
import com.couponoptimizer.model.RecommendationResult;
import com.couponoptimizer.service.CouponRecommendationService;

public class CouponRecommendationServiceTest {

    CouponRecommendationService service =
            new CouponRecommendationService();

    private final LocalDate checkoutDate =
            LocalDate.of(2026, 12, 20);

    private List<CartItem> createCart() {
        return List.of(
            new CartItem("Rice", "Grocery",
                    new BigDecimal("500"), 1),
            new CartItem("Milk", "Dairy",
                    new BigDecimal("100"), 1),
            new CartItem("Shampoo", "Personal Care",
                    new BigDecimal("200"), 1)
        );
    }

    private Coupon createCoupon(
            String code,
            CouponType type,
            String discount,
            String minimum,
            String category) {

        return new Coupon(
                code,
                type,
                new BigDecimal(discount),
                new BigDecimal(minimum),
                category,
                null,
                null,
                false
        );
    }

    // Test 1: Eligible coupons should be recommended
    @Test
    public void testEligibleCouponsAreRecommended() {

        List<Coupon> coupons = List.of(
            createCoupon("SAVE10", CouponType.PERCENTAGE,
                    "10", "500", null)
        );

        RecommendationResult result =
                service.recommendCoupons(
                        createCart(), coupons, checkoutDate);

        assertEquals(1, result.getCouponOptions().size());
    }

    // Test 2: Ineligible coupons should be rejected
    @Test
    public void testIneligibleCouponIsRejected() {

        List<Coupon> coupons = List.of(
            createCoupon("SAVE20", CouponType.PERCENTAGE,
                    "20", "1000", null)
        );

        RecommendationResult result =
                service.recommendCoupons(
                        createCart(), coupons, checkoutDate);

        assertTrue(result.getCouponOptions().isEmpty());
        assertTrue(result.getRejectedCoupons().containsKey("SAVE20"));
    }

    // Test 3: Coupons should be sorted by highest discount
    @Test
    public void testCouponsAreSortedByDiscount() {

        List<Coupon> coupons = List.of(
            createCoupon("SAVE10", CouponType.PERCENTAGE,
                    "10", "500", null),

            createCoupon("SAVE20", CouponType.PERCENTAGE,
                    "20", "500", null)
        );

        RecommendationResult result =
                service.recommendCoupons(
                        createCart(), coupons, checkoutDate);

        List<CouponOption> options = result.getCouponOptions();

        assertEquals(2, options.size());

        assertTrue(
            options.get(0).getDiscount().compareTo(
                options.get(1).getDiscount()) > 0
        );
    }

    // Test 4: Category-specific coupon should calculate
    // discount only on products in that category
    @Test
    public void testCategorySpecificDiscount() {

        List<Coupon> coupons = List.of(
            createCoupon("GROCERY20", CouponType.PERCENTAGE,
                    "20", "300", "Grocery")
        );

        RecommendationResult result =
                service.recommendCoupons(
                        createCart(), coupons, checkoutDate);

        CouponOption option = result.getCouponOptions().get(0);

        // Grocery subtotal = Rs. 500
        // 20% of 500 = Rs. 100
        assertEquals(
            0,
            new BigDecimal("100.00").compareTo(option.getDiscount())
        );
    }

    // Test 5: Unrestricted coupon should apply
    // discount to the entire cart
    @Test
    public void testUnrestrictedCoupon() {

        List<Coupon> coupons = List.of(
            createCoupon("SAVE10", CouponType.PERCENTAGE,
                    "10", "500", null)
        );

        RecommendationResult result =
                service.recommendCoupons(
                        createCart(), coupons, checkoutDate);

        CouponOption option = result.getCouponOptions().get(0);

        // Cart total = Rs. 800
        // 10% of 800 = Rs. 80
        assertEquals(
            0,
            new BigDecimal("80.00").compareTo(option.getDiscount())
        );
    }

    // Test 6: Final payable amount should be correct
    @Test
    public void testFinalPayableAmount() {

        List<Coupon> coupons = List.of(
            createCoupon("SAVE10", CouponType.PERCENTAGE,
                    "10", "500", null)
        );

        RecommendationResult result =
                service.recommendCoupons(
                        createCart(), coupons, checkoutDate);

        CouponOption option = result.getCouponOptions().get(0);

        // Rs. 800 - Rs. 80 = Rs. 720
        assertEquals(
            0,
            new BigDecimal("720.00").compareTo(
                    option.getFinalPayable())
        );
    }

    // Test 7: Expired coupon should not be recommended
    @Test
    public void testExpiredCouponIsRejected() {

        Coupon expiredCoupon = new Coupon(
                "EXPIRED50",
                CouponType.FLAT,
                new BigDecimal("50"),
                new BigDecimal("100"),
                null,
                null,
                LocalDate.of(2026, 12, 10),
                false
        );

        RecommendationResult result =
                service.recommendCoupons(
                        createCart(),
                        List.of(expiredCoupon),
                        checkoutDate);

        assertTrue(result.getCouponOptions().isEmpty());
        assertTrue(
            result.getRejectedCoupons().containsKey("EXPIRED50")
        );
    }

    // Test 8: Multiple eligible coupons should be displayed
    // as separate options, not combined
    @Test
    public void testMultipleCouponsAreSeparateOptions() {

        List<Coupon> coupons = List.of(
            createCoupon("SAVE10", CouponType.PERCENTAGE,
                    "10", "500", null),

            createCoupon("FLAT100", CouponType.FLAT,
                    "100", "500", null),

            createCoupon("GROCERY20", CouponType.PERCENTAGE,
                    "20", "300", "Grocery")
        );

        RecommendationResult result =
                service.recommendCoupons(
                        createCart(), coupons, checkoutDate);

        assertEquals(3, result.getCouponOptions().size());

        // Each coupon is an independent option.
        // No discounts are combined.
        assertFalse(result.getCouponOptions().isEmpty());
    }
}
