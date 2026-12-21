
package com.couponoptimizer;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.couponoptimizer.service.ShoppingHelper;

class ShoppingHelperTest {

    private ShoppingHelper helper;

    @BeforeEach
    void setUp() {
        helper = new ShoppingHelper();
    }

    @Test
    void testValidQuantity() {
        assertTrue(helper.isValidQuantity(2));
    }

    @Test
    void testZeroQuantity() {
        assertFalse(helper.isValidQuantity(0));
    }

    @Test
    void testNegativeQuantity() {
        assertFalse(helper.isValidQuantity(-2));
    }

    @Test
    void testCartLabelWithOneItem() {
        assertEquals("Cart: 1 item", helper.getCartLabel(1));
    }

    @Test
    void testCartLabelWithMultipleItems() {
        assertEquals("Cart: 3 items", helper.getCartLabel(3));
    }

    @Test
    void testCartLabelWithZeroItems() {
        assertEquals("Cart: 0 items", helper.getCartLabel(0));
    }

    @Test
    void testNegativeItemCount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> helper.getCartLabel(-1)
        );
    }

    @Test
    void testResetQuantity() {
        assertEquals(0, helper.resetQuantity());
    }
}

