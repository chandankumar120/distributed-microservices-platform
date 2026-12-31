package com.ecommerce.payments.stripe;

import java.util.List;

import org.springframework.stereotype.Component;

import com.ecommerce.payments.config.ProcessorFieldDefinition;
import com.ecommerce.payments.service.PaymentProcessorParams;

@Component("stripeProcessor")
public class StripeProcessor implements PaymentProcessorParams {
    @Override
    public List<ProcessorFieldDefinition> getConfigFields() {
        return List.of(
                new ProcessorFieldDefinition(
                        "apiKey",
                        "Api Key",
                        "Text",
                        true, true),
                new ProcessorFieldDefinition(
                        "username",
                        "Username",
                        "Text",
                        false, true));
    }
}
