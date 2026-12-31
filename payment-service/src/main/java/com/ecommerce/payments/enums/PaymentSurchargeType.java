package com.ecommerce.payments.enums;

public enum PaymentSurchargeType {
    P("P", "Percentage"),
    A("A", "Absolute");

    private final String key;
    private final String value;

    PaymentSurchargeType(String key, String value) {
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
