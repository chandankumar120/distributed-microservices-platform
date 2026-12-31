package com.ecommerce.payments.service;

import java.util.List;

import com.ecommerce.payments.config.ProcessorFieldDefinition;

public interface PaymentProcessorParams {
    List<ProcessorFieldDefinition> getConfigFields();
}
