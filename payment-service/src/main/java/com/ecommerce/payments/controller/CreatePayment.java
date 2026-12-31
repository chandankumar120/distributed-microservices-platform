package com.ecommerce.payments.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.payments.entity.Payments;
import com.ecommerce.payments.service.ProcessPayment;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("/api/payments")
public class CreatePayment {

    private final ProcessPayment processPayment;

    public CreatePayment(ProcessPayment processPayment) {
        this.processPayment = processPayment;
    }

    @PostMapping("/create")
    public String createPayment(@RequestBody Payments paymentData,
            @RequestHeader(value = "idempotencyKey", required = false) String idempotencyKey) {

        processPayment.process(paymentData,idempotencyKey);

        return "";
    }

}
