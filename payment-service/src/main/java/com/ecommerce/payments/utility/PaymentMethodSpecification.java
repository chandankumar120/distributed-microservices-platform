package com.ecommerce.payments.utility;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.domain.Specification;

import com.ecommerce.payments.entity.PaymentMethods;

import jakarta.persistence.criteria.Predicate;

public class PaymentMethodSpecification {
    public static Specification<PaymentMethods> paymentGateway(Map<String, String> params) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            String paymentName = params.get("label");
            String status = params.get("status");

            if (paymentName != null && !paymentName.isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("paymentName")), "%" + paymentName.toLowerCase() + "%"));
            }
            
            if (status != null && !status.isEmpty()) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
