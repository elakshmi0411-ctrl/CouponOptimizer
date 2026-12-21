
package com.couponoptimizer;
import com.couponoptimizer.service.OrderProcessor;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.couponoptimizer.model.CartItem;
import com.couponoptimizer.model.Coupon;
import com.couponoptimizer.model.CouponOption;
import com.couponoptimizer.model.CouponType;

class OrderProcessorTest {

    private OrderProcessor orderProcessor;

    @BeforeEach
    void setUp() {
        orderProcessor = new OrderProcessor();
    }

    // TEST 1: Calculate cart total
    @Test
    void testCalculateCartTotal() {

        List<CartItem> items = new ArrayList<>();

        items.add(new CartItem(
                "Rice", "Grocery",
                new BigDecimal("500"), 2));

        items.add(new CartItem(
                "Milk", "Dairy",
                new BigDecimal("100"), 1));

        BigDecimal total = orderProcessor.calculateCartTotal(items);

        assertEquals(new BigDecimal("1100"), total);
    }

    // TEST 2: Empty cart total
    @Test
    void testCalculateCartTotalEmptyList() {

        List<CartItem> items = new ArrayList<>();

        BigDecimal total = orderProcessor.calculateCartTotal(items);

        assertEquals(BigDecimal.ZERO, total);
    }

    // TEST 3: Null cart validation
    @Test
    void testCalculateCartTotalNullList() {

        assertThrows(
                IllegalArgumentException.class,
                () -> orderProcessor.calculateCartTotal(null)
        );
    }

    // TEST 4: Calculate discount with no coupon
    @Test
    void testCalculateDiscountWithoutCoupon() {

        BigDecimal discount =
                orderProcessor.calculateDiscount(null);

        assertEquals(BigDecimal.ZERO, discount);
    }

    // TEST 5: Calculate discount with coupon
    @Test
    void testCalculateDiscountWithCoupon() {

        Coupon coupon = new Coupon(
                "FLAT100",
                CouponType.FLAT,
                new BigDecimal("100"),
                new BigDecimal("500"),
                null, null, null, false
        );

        CouponOption option = new CouponOption(
                coupon,
                new BigDecimal("100"),
                new BigDecimal("1000")
        );

        BigDecimal discount =
                orderProcessor.calculateDiscount(option);

        assertEquals(new BigDecimal("100"), discount);
    }

    // TEST 6: Final payable without coupon
    @Test
    void testCalculateFinalPayableWithoutCoupon() {

        BigDecimal total = new BigDecimal("1100");

        BigDecimal payable =
                orderProcessor.calculateFinalPayable(total, null);

        assertEquals(total, payable);
    }

    // TEST 7: Final payable with coupon
    @Test
    void testCalculateFinalPayableWithCoupon() {

        Coupon coupon = new Coupon(
                "FLAT100",
                CouponType.FLAT,
                new BigDecimal("100"),
                new BigDecimal("500"),
                null, null, null, false
        );

        CouponOption option = new CouponOption(
                coupon,
                new BigDecimal("100"),
                new BigDecimal("1000")
        );

        BigDecimal payable =
                orderProcessor.calculateFinalPayable(
                        new BigDecimal("1100"), option);

        assertEquals(new BigDecimal("1000"), payable);
    }

    // TEST 8: Invalid null cart total
    @Test
    void testCalculateFinalPayableNullTotal() {

        assertThrows(
                IllegalArgumentException.class,
                () -> orderProcessor.calculateFinalPayable(null, null)
        );
    }

    // TEST 9: Invalid negative cart total
    @Test
    void testCalculateFinalPayableNegativeTotal() {

        assertThrows(
                IllegalArgumentException.class,
                () -> orderProcessor.calculateFinalPayable(
                        new BigDecimal("-100"), null)
        );
    }

    // TEST 10: Coupon code without coupon
    @Test
    void testGetCouponCodeWithoutCoupon() {

        String code = orderProcessor.getCouponCode(null);

        assertEquals("No coupon applied", code);
    }

    // TEST 11: Coupon code with coupon
    @Test
    void testGetCouponCodeWithCoupon() {

        Coupon coupon = new Coupon(
                "FLAT100",
                CouponType.FLAT,
                new BigDecimal("100"),
                new BigDecimal("500"),
                null, null, null, false
        );

        CouponOption option = new CouponOption(
                coupon,
                new BigDecimal("100"),
                new BigDecimal("1000")
        );

        String code = orderProcessor.getCouponCode(option);

        assertEquals("FLAT100", code);
    }
}
