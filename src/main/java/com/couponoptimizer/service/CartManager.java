
package com.couponoptimizer.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.couponoptimizer.model.CartItem;
import com.couponoptimizer.model.Product;

public class CartManager {

    private final List<CartItem> cart;

    public CartManager() {
        cart = new ArrayList<>();
    }

    // Add product to cart
    public void addProduct(Product product, int quantity) {

        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero");
        }

        for (int i = 0; i < cart.size(); i++) {

            CartItem item = cart.get(i);

            if (item.getName().equals(product.getName())) {

                cart.set(i, new CartItem(
                        item.getName(),
                        item.getCategory(),
                        item.getUnitPrice(),
                        item.getQuantity() + quantity
                ));

                return;
            }
        }

        cart.add(new CartItem(
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                quantity
        ));
    }

    // Increase item quantity
    public void increaseQuantity(int index) {

        CartItem item = getItem(index);

        cart.set(index, new CartItem(
                item.getName(),
                item.getCategory(),
                item.getUnitPrice(),
                item.getQuantity() + 1
        ));
    }

    // Decrease item quantity
    public void decreaseQuantity(int index) {

        CartItem item = getItem(index);

        if (item.getQuantity() > 1) {
            cart.set(index, new CartItem(
                    item.getName(),
                    item.getCategory(),
                    item.getUnitPrice(),
                    item.getQuantity() - 1
            ));
        }
    }

    // Remove item from cart
    public void removeItem(int index) {
        getItem(index);
        cart.remove(index);
    }

    // Get item safely
    private CartItem getItem(int index) {

        if (index < 0 || index >= cart.size()) {
            throw new IndexOutOfBoundsException("Invalid cart index");
        }

        return cart.get(index);
    }

    // Calculate total cart amount
    public BigDecimal calculateTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart) {
            total = total.add(item.getSubtotal());
        }

        return total;
    }

    // Calculate total quantity of products
    public int getTotalQuantity() {

        int total = 0;

        for (CartItem item : cart) {
            total += item.getQuantity();
        }

        return total;
    }

    // Get cart items
    public List<CartItem> getCartItems() {
        return new ArrayList<>(cart);
    }

    // Check whether cart is empty
    public boolean isEmpty() {
        return cart.isEmpty();
    }

    // Get number of different products
    public int getProductCount() {
        return cart.size();
    }

    // Clear cart
    public void clearCart() {
        cart.clear();
    }
}
