
package com.couponoptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.couponoptimizer.calculator.DiscountCalculator;
import com.couponoptimizer.model.Coupon;
import com.couponoptimizer.model.CouponType;

public class DiscountCalculatorTest {

    DiscountCalculator calculator = new DiscountCalculator();

    // Test 1: Calculate 10% percentage discount
    @Test
    public void testPercentageDiscount() {
        Coupon coupon = new Coupon(
                "SAVE10", CouponType.PERCENTAGE,
                new BigDecimal("10"), new BigDecimal("500"),
                null, null, null, false);

        BigDecimal result = calculator.calculateDiscount(
                new BigDecimal("1000"), coupon);

        assertEquals(0, new BigDecimal("100.00").compareTo(result));
    }

    // Test 2: Calculate flat discount
    @Test
    public void testFlatDiscount() {
        Coupon coupon = new Coupon(
                "FLAT100", CouponType.FLAT,
                new BigDecimal("100"), new BigDecimal("500"),
                null, null, null, false);

        BigDecimal result = calculator.calculateDiscount(
                new BigDecimal("1000"), coupon);

        assertEquals(0, new BigDecimal("100.00").compareTo(result));
    }

    // Test 3: Discount cannot exceed eligible amount
    @Test
    public void testDiscountCannotExceedEligibleAmount() {
        Coupon coupon = new Coupon(
                "FLAT500", CouponType.FLAT,
                new BigDecimal("500"), new BigDecimal("100"),
                null, null, null, false);

        BigDecimal result = calculator.calculateDiscount(
                new BigDecimal("200"), coupon);

        assertEquals(0, new BigDecimal("200.00").compareTo(result));
    }

    // Test 4: Calculate 20% percentage discount
    @Test
    public void testTwentyPercentDiscount() {
        Coupon coupon = new Coupon(
                "SAVE20", CouponType.PERCENTAGE,
                new BigDecimal("20"), new BigDecimal("500"),
                null, null, null, false);

        BigDecimal result = calculator.calculateDiscount(
                new BigDecimal("1500"), coupon);

        assertEquals(0, new BigDecimal("300.00").compareTo(result));
    }

    // Test 5: Zero percentage discount
    @Test
    public void testZeroPercentageDiscount() {
        Coupon coupon = new Coupon(
                "ZERO", CouponType.PERCENTAGE,
                BigDecimal.ZERO, new BigDecimal("100"),
                null, null, null, false);

        BigDecimal result = calculator.calculateDiscount(
                new BigDecimal("1000"), coupon);

        assertEquals(0, BigDecimal.ZERO.compareTo(result));
    }

    // Test 6: Calculate discount with decimal values
    @Test
    public void testDecimalPercentageDiscount() {
        Coupon coupon = new Coupon(
                "SAVE15", CouponType.PERCENTAGE,
                new BigDecimal("15"), new BigDecimal("100"),
                null, null, null, false);

        BigDecimal result = calculator.calculateDiscount(
                new BigDecimal("999.99"), coupon);

        assertEquals(0, new BigDecimal("150.00").compareTo(result));
    }

    // Test 7: Check rounding for percentage discount
    @Test
    public void testPercentageDiscountRounding() {
        Coupon coupon = new Coupon(
                "SAVE10", CouponType.PERCENTAGE,
                new BigDecimal("10"), new BigDecimal("100"),
                null, null, null, false);

        BigDecimal result = calculator.calculateDiscount(
                new BigDecimal("99.99"), coupon);

        assertEquals(0, new BigDecimal("10.00").compareTo(result));
    }

    // Test 8: Flat discount equal to eligible amount
    @Test
    public void testFlatDiscountEqualToEligibleAmount() {
        Coupon coupon = new Coupon(
                "FLAT200", CouponType.FLAT,
                new BigDecimal("200"), new BigDecimal("100"),
                null, null, null, false);

        BigDecimal result = calculator.calculateDiscount(
                new BigDecimal("200"), coupon);

        assertEquals(0, new BigDecimal("200.00").compareTo(result));
    }
}
