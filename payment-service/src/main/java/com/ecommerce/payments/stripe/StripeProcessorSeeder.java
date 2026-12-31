package com.ecommerce.payments.stripe;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.ecommerce.payments.entity.PaymentProcessors;
import com.ecommerce.payments.repo.PaymentProcessorRepo;

@Component
public class StripeProcessorSeeder implements CommandLineRunner {
    private final PaymentProcessorRepo paymentProcessorRepo;

    public StripeProcessorSeeder(PaymentProcessorRepo paymentProcessorRepo) {
        this.paymentProcessorRepo = paymentProcessorRepo;
    }

    @Override
    public void run(String... args) {

        if (!paymentProcessorRepo.existsByProcessorService("stripe")) {

            PaymentProcessors processor = new PaymentProcessors();
            processor.setProcessor("Stripe");
            processor.setProcessorService("stripe");

            paymentProcessorRepo.save(processor);
        }
    }
}
