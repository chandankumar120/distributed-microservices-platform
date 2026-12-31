package com.ecommerce.user.utility;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.domain.Specification;

import com.ecommerce.user.model.Users;

import jakarta.persistence.criteria.Predicate;

public class UserSpecification {

    public static Specification<Users> filterUsers(
            Map<String, String> params) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            String name = params.get("q");
            if (name != null && !name.isEmpty()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("name")),
                                "%" + name.toLowerCase() + "%"));
            }

            String email = params.get("email");
            if (email != null && !email.isEmpty()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("email")),
                                "%" + email.toLowerCase() + "%"));
            }

            String userType = params.get("userType");
            if (userType != null && !userType.isEmpty()) {
                predicates.add(
                        cb.equal(root.get("userType"), userType));
            }

            String status = params.get("status");
            if (status != null && !status.isEmpty()) {
                predicates.add(
                        cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
