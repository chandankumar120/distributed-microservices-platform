package com.ecommerce.payments.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ecommerce.payments.entity.PaymentProcessors;

public interface PaymentProcessorRepo extends JpaRepository<PaymentProcessors, Long> {

    @Query("""
    SELECT p FROM PaymentProcessors p
    WHERE (:q IS NULL OR :q = '' OR p.processorService LIKE CONCAT(:q, '%'))
    """)
    Page<PaymentProcessors> getProcessors(@Param("q") String q, Pageable pageable);

    boolean existsByProcessorService(String processorService);
}
