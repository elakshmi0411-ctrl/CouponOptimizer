
package com.couponoptimizer;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.couponoptimizer.model.Product;
import com.couponoptimizer.service.CartManager;

public class CartManagerTest {

    private CartManager cartManager;
    private Product rice;

    @BeforeEach
    void setUp() {
        cartManager = new CartManager();

        rice = new Product(
                1,
                "Rice",
                "Grocery",
                new BigDecimal("500")
        );
    }

    @Test
    void testAddProduct() {
        cartManager.addProduct(rice, 2);

        assertEquals(1, cartManager.getProductCount());
        assertEquals(2, cartManager.getTotalQuantity());
    }

    @Test
    void testAddDuplicateProduct() {
        cartManager.addProduct(rice, 2);
        cartManager.addProduct(rice, 3);

        assertEquals(1, cartManager.getProductCount());
        assertEquals(5, cartManager.getTotalQuantity());
    }

    @Test
    void testCalculateTotal() {
        cartManager.addProduct(rice, 2);

        assertEquals(
                new BigDecimal("1000"),
                cartManager.calculateTotal()
        );
    }

    @Test
    void testIncreaseQuantity() {
        cartManager.addProduct(rice, 2);
        cartManager.increaseQuantity(0);

        assertEquals(3, cartManager.getTotalQuantity());
    }

    @Test
    void testDecreaseQuantity() {
        cartManager.addProduct(rice, 3);
        cartManager.decreaseQuantity(0);

        assertEquals(2, cartManager.getTotalQuantity());
    }

    @Test
    void testDecreaseQuantityDoesNotGoBelowOne() {
        cartManager.addProduct(rice, 1);
        cartManager.decreaseQuantity(0);

        assertEquals(1, cartManager.getTotalQuantity());
    }

    @Test
    void testRemoveItem() {
        cartManager.addProduct(rice, 2);
        cartManager.removeItem(0);

        assertTrue(cartManager.isEmpty());
    }

    @Test
    void testEmptyCart() {
        assertTrue(cartManager.isEmpty());

        assertEquals(
                BigDecimal.ZERO,
                cartManager.calculateTotal()
        );
    }

    @Test
    void testClearCart() {
        cartManager.addProduct(rice, 2);
        cartManager.clearCart();

        assertTrue(cartManager.isEmpty());
        assertEquals(0, cartManager.getTotalQuantity());
    }

    @Test
    void testNullProduct() {
        assertThrows(
                IllegalArgumentException.class,
                () -> cartManager.addProduct(null, 1)
        );
    }

    @Test
    void testInvalidQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> cartManager.addProduct(rice, 0)
        );
    }

    @Test
    void testInvalidCartIndex() {
        assertThrows(
                IndexOutOfBoundsException.class,
                () -> cartManager.removeItem(0)
        );
    }
}
