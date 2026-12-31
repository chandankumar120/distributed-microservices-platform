package com.ecommerce.payments.dto;

import java.util.Map;

public class PaymentResponseDTO {
    private Long id;
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    private String paymentName;

    public String getPaymentName() {
        return paymentName;
    }

    public void setPaymentName(String paymentName) {
        this.paymentName = paymentName;
    }

    private Long processorId;

    public Long getProcessorId() {
        return processorId;
    }

    public void setProcessorId(Long processorId) {
        this.processorId = processorId;
    }

    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    private Map<String, Object> processorParams;

    public Map<String, Object> getProcessorParams() {
        return processorParams;
    }

    public void setProcessorParams(Map<String, Object> processorParams) {
        this.processorParams = processorParams;
    }
}
