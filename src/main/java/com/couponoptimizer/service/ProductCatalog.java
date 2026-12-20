
package com.couponoptimizer.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.couponoptimizer.model.Product;

public class ProductCatalog {

    private List<Product> products;

    public ProductCatalog() {

        products = new ArrayList<>();

        products.add(new Product(1, "Rice", "Grocery",
                new BigDecimal("500")));

        products.add(new Product(2, "Milk", "Dairy",
                new BigDecimal("100")));

        products.add(new Product(3, "Shampoo", "Personal Care",
                new BigDecimal("200")));

        products.add(new Product(4, "Bread", "Bakery",
                new BigDecimal("40")));

        products.add(new Product(5, "Eggs", "Dairy",
                new BigDecimal("80")));

        products.add(new Product(6, "Soap", "Personal Care",
                new BigDecimal("50")));
    }

    public List<Product> getProducts() {
        return products;
    }

    public Product getProductById(int id) {

        for (Product product : products) {

            if (product.getId() == id) {
                return product;
            }
        }

        return null;
    }
}
