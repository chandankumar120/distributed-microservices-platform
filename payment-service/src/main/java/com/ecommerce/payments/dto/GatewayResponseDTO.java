package com.ecommerce.payments.dto;

import java.util.Map;

import com.ecommerce.payments.enums.PaymentStatus;

public class GatewayResponseDTO {
    Map<String, Object> saveResponse;
    public Map<String, Object> getSaveResponse() {
        return saveResponse;
    }
    public void setSaveResponse(Map<String, Object> saveResponse) {
        this.saveResponse = saveResponse;
    }
    Map<String, Object> clientResponse;
    public Map<String, Object> getClientResponse() {
        return clientResponse;
    }

    public void setClientResponse(Map<String, Object> clientResponse) {
        this.clientResponse = clientResponse;
    }
    
    PaymentStatus status;
    public PaymentStatus getStatus() {
        return status;
    }
    public void setStatus(PaymentStatus status) {
        this.status = status;
    }
}
