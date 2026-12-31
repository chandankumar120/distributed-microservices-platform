package com.ecommerce.payments.utility;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.ecommerce.payments.entity.PaymentProcessors;
import com.ecommerce.payments.repo.PaymentMethodRepo;
import com.ecommerce.payments.repo.PaymentProcessorRepo;
import com.ecommerce.payments.repo.PaymentRepo;
import com.ecommerce.payments.service.PaymentGateway;

@Component
public class GetProcessorByPaymentId {
    private final PaymentMethodRepo paymentMethodRepo;
    private final PaymentProcessorRepo paymentProcessorRepo;

    public GetProcessorByPaymentId(PaymentRepo paymentRepo,
            Map<String, PaymentGateway> paymentGateway,
            PaymentMethodRepo paymentMethodRepo,
            PaymentProcessorRepo paymentProcessorRepo) {
        this.paymentMethodRepo = paymentMethodRepo;
        this.paymentProcessorRepo = paymentProcessorRepo;
    }

    public String getProcessor(Long paymentId) {
        PaymentMethodProjection paymentMethodProjection = paymentMethodRepo.findProjectedById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment method not found"));

        Long processorId = paymentMethodProjection.getProcessorId();
        PaymentProcessors paymentProcessors = paymentProcessorRepo.getReferenceById(processorId);
        String processor = paymentProcessors.getProcessorService();
        return processor;
    }
}
