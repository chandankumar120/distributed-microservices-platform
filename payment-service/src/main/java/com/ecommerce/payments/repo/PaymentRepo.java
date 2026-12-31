package com.ecommerce.payments.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecommerce.payments.entity.Payments;

public interface PaymentRepo extends JpaRepository<Payments, Long> {

    Optional<Payments> findByPaymentIdAndIdempotencyKey(
            Long paymentId,
            String idempotencyKey);

    // boolean existsByIdempotencyKeyAndStatus(String idempotencyKey, String
    // status);
}
