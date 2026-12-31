package com.ecommerce.payments.icici;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.ecommerce.payments.entity.PaymentProcessors;
import com.ecommerce.payments.repo.PaymentProcessorRepo;

@Component
public class IciciProcessorSeeder implements CommandLineRunner {
    private final PaymentProcessorRepo paymentProcessorRepo;

    public IciciProcessorSeeder(PaymentProcessorRepo paymentProcessorRepo) {
        this.paymentProcessorRepo = paymentProcessorRepo;
    }

    @Override
    public void run(String... args) {

        if (!paymentProcessorRepo.existsByProcessorService("icici")) {

            PaymentProcessors processor = new PaymentProcessors();
            processor.setProcessor("ICICI");
            processor.setProcessorService("icici");

            paymentProcessorRepo.save(processor);
        }
    }
}
