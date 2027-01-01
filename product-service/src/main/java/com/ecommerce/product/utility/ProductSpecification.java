package com.ecommerce.product.utility;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.jpa.domain.Specification;

import com.ecommerce.product.model.Product;

import jakarta.persistence.criteria.Predicate;

public class ProductSpecification {
    public static Specification<Product> getProduct(Map<String, String> params) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            String q = params.get("q");
            if (q != null && !q.isBlank()) {
                predicates.add(
                        cb.like(cb.lower(root.join("productDescription").get("name")), "%" + q.toLowerCase() + "%"));
            }

            String categoryIds = params.get("categoryIds");
            if (categoryIds != null && !categoryIds.isEmpty()) {
                Set<Integer> ids = Arrays.stream(categoryIds.split(","))
                        .map(s -> s.trim())
                        .filter(s -> !s.isEmpty())
                        .map(i -> Integer.valueOf(i))
                        .collect(Collectors.toSet());
                predicates.add(root.join("productCategories").get("categoryId").in(ids));
                query.distinct(true);
            }

            String minPrice = params.get("minPrice");
            if (minPrice != null && !minPrice.isBlank()) {
                BigDecimal min = new BigDecimal(minPrice.trim());
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), min));
            }

            String maxPrice = params.get("maxPrice");
            if (maxPrice != null && !maxPrice.isBlank()) {
                BigDecimal max = new BigDecimal(maxPrice.trim());
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), max));
            }

            String status = params.get("status");
            if (status != null && !status.isBlank()) {
                Character statusChar = status.trim().charAt(0);
                predicates.add(cb.equal(root.get("status"), statusChar));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
