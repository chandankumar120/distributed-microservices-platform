package com.ecommerce.payments.entity;

import com.ecommerce.payments.enums.PaymentMethodStatuses;
import com.ecommerce.payments.enums.PaymentSurchargeType;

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
@Table(name = "payment_methods")
public class PaymentMethods {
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
    private PaymentMethodStatuses status = PaymentMethodStatuses.D;

    @Column(name = "payment_name")
    private String paymentName;
    
    @NotBlank(message = "processorId is required")
    @Column(name = "processor_id")
    private Long processorId;


    public Long getProcessorId() {
        return processorId;
    }

    public void setProcessorId(Long processorId) {
        this.processorId = processorId;
    }

    @Column(name = "processor_params", columnDefinition = "TEXT")
    public String processorParams;

    @Column(nullable = false)
    public double surcharge = 0.0;

    @Column(name = "surcharge_type", length = 1, nullable = false)
    @Enumerated(EnumType.STRING)
    public PaymentSurchargeType surchargeType = PaymentSurchargeType.A;

    public double getSurcharge() {
        return surcharge;
    }

    public void setSurcharge(double surcharge) {
        this.surcharge = surcharge;
    }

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

    public PaymentMethodStatuses getStatus() {
        return status;
    }

    public void setStatus(PaymentMethodStatuses status) {
        this.status = status;
    }
}
