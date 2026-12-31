/*
 * Decompiled with CFR 0.152.
 */
package com.example.order.enums;

public enum OrderStatus {
    OPEN("O", "Order Created"),
    PAID("P", "Order Paid"),
    PENDING("I", "Payment Pending"),
    CONFIRMED("C", "Order Confirmed"),
    SHIPPED("S", "Shipped"),
    DELIVERED("D", "Delivered"),
    CANCELLED("X", "Cancelled");

    private final String code;
    private final String description;

    private OrderStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return this.code;
    }

    public String getDescription() {
        return this.description;
    }
}

