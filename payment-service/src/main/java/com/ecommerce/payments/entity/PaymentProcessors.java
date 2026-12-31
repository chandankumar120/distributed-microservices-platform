package com.ecommerce.payments.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "payment_processors")
public class PaymentProcessors {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "processor_id")
    private Long processorId;

    private String processor;

    @Column(name = "processor_service")
    private String processorService;

    public String getProcessorService() {
        return processorService;
    }

    public void setProcessorService(String processorService) {
        this.processorService = processorService;
    }

    public String getProcessor() {
        return processor;
    }

    public void setProcessor(String processor) {
        this.processor = processor;
    }
}
