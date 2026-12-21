package com.couponoptimizer.service;



public class ShoppingHelper {

    public boolean isValidQuantity(int quantity) {
        return quantity > 0;
    }

    public String getCartLabel(int totalItems) {

        if (totalItems < 0) {
            throw new IllegalArgumentException(
                    "Item count cannot be negative");
        }

        return "Cart: " + totalItems
                + (totalItems == 1 ? " item" : " items");
    }

    public int resetQuantity() {
        return 0;
    }
}

