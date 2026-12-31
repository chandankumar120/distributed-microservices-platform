package com.ecommerce.user.utility;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.domain.Specification;

import com.ecommerce.user.model.UserProfile;

import jakarta.persistence.criteria.Predicate;

public class UserProfileSpecification {
    public static Specification<UserProfile> filterProfiles(Map<String, String> params) {

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            predicates.add(
                    cb.equal(root.get("user").get("id"), UserUtility.getUserId()));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
