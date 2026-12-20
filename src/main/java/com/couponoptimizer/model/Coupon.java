
package com.couponoptimizer.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Coupon {

    private String code;
    private CouponType type;
    private BigDecimal discountValue;
    private BigDecimal minimumPurchase;
    private String applicableCategory;
    private LocalDate startDate;
    private LocalDate expiryDate;
    private boolean exclusive;

    public Coupon(String code, CouponType type,
                  BigDecimal discountValue,
                  BigDecimal minimumPurchase,
                  String applicableCategory,
                  LocalDate startDate,
                  LocalDate expiryDate,
                  boolean exclusive) {

        this.code = code;
        this.type = type;
        this.discountValue = discountValue;
        this.minimumPurchase = minimumPurchase;
        this.applicableCategory = applicableCategory;
        this.startDate = startDate;
        this.expiryDate = expiryDate;
        this.exclusive = exclusive;
    }

    public String getCode() {
        return code;
    }

    public CouponType getType() {
        return type;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public BigDecimal getMinimumPurchase() {
        return minimumPurchase;
    }

    public String getApplicableCategory() {
        return applicableCategory;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public boolean isExclusive() {
        return exclusive;
    }
}
