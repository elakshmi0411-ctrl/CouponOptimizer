
package com.couponoptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.couponoptimizer.model.Product;
import com.couponoptimizer.service.ProductCatalog;

public class ProductCatalogTest {

    ProductCatalog catalog = new ProductCatalog();

    // Test 1: Verify catalogue contains six products
    @Test
    public void testProductCount() {
        assertEquals(6, catalog.getProducts().size());
    }

    // Test 2: Verify Rice product details
    @Test
    public void testRiceProduct() {
        Product product = catalog.getProductById(1);

        assertNotNull(product);
        assertEquals("Rice", product.getName());
        assertEquals("Grocery", product.getCategory());
    }

    // Test 3: Verify Milk product details
    @Test
    public void testMilkProduct() {
        Product product = catalog.getProductById(2);

        assertNotNull(product);
        assertEquals("Milk", product.getName());
        assertEquals("Dairy", product.getCategory());
    }

    // Test 4: Verify Shampoo product details
    @Test
    public void testShampooProduct() {
        Product product = catalog.getProductById(3);

        assertNotNull(product);
        assertEquals("Shampoo", product.getName());
        assertEquals("Personal Care", product.getCategory());
    }

    // Test 5: Verify Bread product details
    @Test
    public void testBreadProduct() {
        Product product = catalog.getProductById(4);

        assertNotNull(product);
        assertEquals("Bread", product.getName());
        assertEquals("Bakery", product.getCategory());
    }

    // Test 6: Verify product price
    @Test
    public void testProductPrice() {
        Product product = catalog.getProductById(1);

        assertNotNull(product);
        assertEquals(0,
                product.getPrice().compareTo(
                        new java.math.BigDecimal("500")));
    }

    // Test 7: Invalid product ID should return null
    @Test
    public void testInvalidProductId() {
        assertNull(catalog.getProductById(100));
    }
}
