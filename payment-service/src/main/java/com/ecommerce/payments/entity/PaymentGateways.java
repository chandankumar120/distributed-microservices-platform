package com.ecommerce.payments.entity;

import com.ecommerce.payments.enums.PaymentGatewayStatuses;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "payment_gateways")
public class PaymentGateways {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Enumerated(EnumType.STRING)
    @Column(length = 1, nullable = false)
    private PaymentGatewayStatuses status = PaymentGatewayStatuses.D;

    @Column(name = "payment_name")
    private String paymentName;
    
    @NotBlank(message = "paymentProcessor is required")
    @Column(name = "payment_processor")
    private String paymentProcessor;

    public String getPaymentProcessor() {
        return paymentProcessor;
    }

    public void setPaymentProcessor(String paymentProcessor) {
        this.paymentProcessor = paymentProcessor;
    }

    @Column(name = "processor_params", columnDefinition = "TEXT")
    public String processorParams;

    public String getProcessorParams() {
        return processorParams;
    }

    public void setProcessorParams(String processorParams) {
        this.processorParams = processorParams;
    }

    public String getPaymentName() {
        return paymentName;
    }

    public void setPaymentName(String paymentName) {
        this.paymentName = paymentName;
    }

    public PaymentGatewayStatuses getStatus() {
        return status;
    }

    public void setStatus(PaymentGatewayStatuses status) {
        this.status = status;
    }
}
