
package com.couponoptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.couponoptimizer.model.CartItem;
import com.couponoptimizer.model.Coupon;
import com.couponoptimizer.model.CouponType;
import com.couponoptimizer.service.CouponService;

public class CouponServiceTest {

    CouponService service = new CouponService();

    private List<CartItem> createCart() {
        return List.of(
            new CartItem("Rice", "Grocery",
                    new BigDecimal("500"), 1),
            new CartItem("Milk", "Dairy",
                    new BigDecimal("100"), 1)
        );
    }

    // Test 1: Valid coupon should be eligible
    @Test
    public void testValidCoupon() {
        Coupon coupon = new Coupon(
                "SAVE10", CouponType.PERCENTAGE,
                new BigDecimal("10"), new BigDecimal("500"),
                null, null, null, false);

        String result = service.validateCoupon(
                coupon, createCart(), LocalDate.of(2026, 12, 20));

        assertEquals("Eligible", result);
    }

    // Test 2: Coupon should be rejected below minimum purchase
    @Test
    public void testMinimumPurchaseNotMet() {
        Coupon coupon = new Coupon(
                "SAVE10", CouponType.PERCENTAGE,
                new BigDecimal("10"), new BigDecimal("1000"),
                null, null, null, false);

        String result = service.validateCoupon(
                coupon, createCart(), LocalDate.of(2026, 12, 20));

        assertNotEquals("Eligible", result);
    }

    // Test 3: Coupon should be eligible at exact minimum purchase
    @Test
    public void testExactMinimumPurchase() {
        Coupon coupon = new Coupon(
                "SAVE10", CouponType.PERCENTAGE,
                new BigDecimal("10"), new BigDecimal("600"),
                null, null, null, false);

        String result = service.validateCoupon(
                coupon, createCart(), LocalDate.of(2026, 12, 20));

        assertEquals("Eligible", result);
    }

    // Test 4: Coupon should be rejected before its start date
    @Test
    public void testCouponBeforeStartDate() {
        Coupon coupon = new Coupon(
                "FUTURE10", CouponType.PERCENTAGE,
                new BigDecimal("10"), new BigDecimal("100"),
                null,
                LocalDate.of(2026, 12, 25),
                LocalDate.of(2027, 1, 25),
                false);

        String result = service.validateCoupon(
                coupon, createCart(), LocalDate.of(2026, 12, 20));

        assertNotEquals("Eligible", result);
    }

    // Test 5: Coupon should be eligible on its start date
    @Test
    public void testCouponOnStartDate() {
        Coupon coupon = new Coupon(
                "START10", CouponType.PERCENTAGE,
                new BigDecimal("10"), new BigDecimal("100"),
                null,
                LocalDate.of(2026, 12, 20),
                LocalDate.of(2027, 1, 20),
                false);

        String result = service.validateCoupon(
                coupon, createCart(), LocalDate.of(2026, 12, 20));

        assertEquals("Eligible", result);
    }

    // Test 6: Expired coupon should be rejected
    @Test
    public void testExpiredCoupon() {
        Coupon coupon = new Coupon(
                "EXPIRED10", CouponType.PERCENTAGE,
                new BigDecimal("10"), new BigDecimal("100"),
                null,
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 12, 10),
                false);

        String result = service.validateCoupon(
                coupon, createCart(), LocalDate.of(2026, 12, 20));

        assertNotEquals("Eligible", result);
    }

    // Test 7: Coupon should be eligible on its expiry date
    @Test
    public void testCouponOnExpiryDate() {
        Coupon coupon = new Coupon(
                "LASTDAY10", CouponType.PERCENTAGE,
                new BigDecimal("10"), new BigDecimal("100"),
                null,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 20),
                false);

        String result = service.validateCoupon(
                coupon, createCart(), LocalDate.of(2026, 12, 20));

        assertEquals("Eligible", result);
    }

    // Test 8: Coupon for unavailable category should be rejected
    @Test
    public void testUnavailableCategory() {
        Coupon coupon = new Coupon(
                "FASHION20", CouponType.PERCENTAGE,
                new BigDecimal("20"), new BigDecimal("100"),
                "Fashion", null, null, false);

        String result = service.validateCoupon(
                coupon, createCart(), LocalDate.of(2026, 12, 20));

        assertNotEquals("Eligible", result);
    }
}
