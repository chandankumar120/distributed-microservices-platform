package com.ecommerce.payments.stripe;

import java.util.List;

import org.springframework.stereotype.Component;

import com.ecommerce.payments.config.GatewayFieldDefinition;
import com.ecommerce.payments.service.PaymentProcessorParams;

@Component("stripeProcessor")
public class StripeGateway implements PaymentProcessorParams {
    @Override
    public List<GatewayFieldDefinition> getConfigFields() {
        return List.of(
                new GatewayFieldDefinition(
                        "apiKey",
                        "Api Key",
                        "Text",
                        true, true),
                new GatewayFieldDefinition(
                        "username",
                        "Username",
                        "Text",
                        false, true));
    }
}
