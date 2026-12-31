package com.ecommerce.payments.service;


import com.ecommerce.payments.entity.Payments;
import com.ecommerce.payments.repo.PaymentRepo;

public class ProcessPayment {

    private final PaymentRepo paymentRepo;

    public ProcessPayment(PaymentRepo paymentRepo) {
        this.paymentRepo = paymentRepo;
    }

    public String process(Payments paymentData, String idempotencyKey) {
        Long paymentId = paymentData.getPaymentId();

        // Long id = paymentRepo.isPaymentExist(paymentId, idempotencyKey);
        return "";
    }
}
