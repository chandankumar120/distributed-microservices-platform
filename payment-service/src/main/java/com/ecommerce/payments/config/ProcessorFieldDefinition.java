package com.ecommerce.payments.config;

public class ProcessorFieldDefinition {
    private String key;
    private String label;
    private String type;
    private boolean required;
    private boolean secret;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public boolean isSecret() {
        return secret;
    }

    public void setSecret(boolean secret) {
        this.secret = secret;
    }

    public ProcessorFieldDefinition() {

    }

    public ProcessorFieldDefinition(String key, String label, String type, boolean required, boolean secret) {
        this.key = key;
        this.label = label;
        this.type = type;
        this.required = required;
        this.secret = secret;
    }
}
