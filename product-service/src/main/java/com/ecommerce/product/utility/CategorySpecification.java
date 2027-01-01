package com.ecommerce.product.utility;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.domain.Specification;

import com.ecommerce.product.model.Category;

import jakarta.persistence.criteria.Predicate;

public class CategorySpecification {
    public static Specification<Category> getCategories(Map<String, String> params) {
        return (root, query, cb) -> {
            List<Predicate> predicate = new ArrayList<>();

            String searchQuery = params.get("q");
            if (searchQuery != null && !searchQuery.isEmpty()) {
                predicate.add(cb.like(cb.lower(root.join("categoryDescriptions").get("name")),
                        "%" + searchQuery.toLowerCase() + "%"));
            }

            String status = params.get("status");
            if (status != null && !status.isEmpty()) {
                predicate.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicate.toArray(new Predicate[0]));
        };
    }
}
