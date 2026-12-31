package com.ecommerce.payments.enums;

public enum PaymentStatus {
    I("I", "Initiated"),
    P("P", "Pending"),
    S("S", "Success"),
    F("F", "Failed"),
    R("R", "Refunded"),
    C("C", "Cancelled");

    private final String key;
    private final String value;

    PaymentStatus(String key, String value) {
        this.key = key;
        this.value = value;
    }

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }
}
