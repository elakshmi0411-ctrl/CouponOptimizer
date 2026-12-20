
package com.couponoptimizer.model;

import java.math.BigDecimal;

public class CartItem {

    private String name;
    private String category;
    private BigDecimal unitPrice;
    private int quantity;

    public CartItem(String name, String category,
                    BigDecimal unitPrice, int quantity) {

        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
