package com.ecommerce.payments.icici;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ecommerce.payments.config.ProcessorFieldDefinition;
import com.ecommerce.payments.service.PaymentProcessorParams;

@Service("iciciProcessor")
public class IciciProcessor implements PaymentProcessorParams {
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
