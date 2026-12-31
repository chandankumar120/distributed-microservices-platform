package com.ecommerce.payments.enums;

public enum PaymentMethodStatuses {
    A("A", "Active"),
    D("A", "Disable");

    private final String key;
    private final String value;

    PaymentMethodStatuses(String key, String value) {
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
