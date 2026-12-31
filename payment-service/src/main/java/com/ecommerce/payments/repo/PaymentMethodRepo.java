package com.ecommerce.payments.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.ecommerce.payments.entity.PaymentMethods;
import com.ecommerce.payments.utility.PaymentMethodProjection;

public interface PaymentMethodRepo extends JpaRepository<PaymentMethods, Long>,JpaSpecificationExecutor<PaymentMethods> {
    Optional<PaymentMethodProjection> findProjectedById(Long id);
}
