package com.sealease.user.repository.specifications;

import com.sealease.user.model.entity.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {

    public static Specification<User> withKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) return null;

            String likePattern = "%" + keyword.toLowerCase() + "%";

            Predicate usernamePredicate = cb.like(cb.lower(root.get("username")), likePattern);
            Predicate firstNamePredicate = cb.like(cb.lower(root.get("firstName")), likePattern);
            Predicate lastNamePredicate = cb.like(cb.lower(root.get("lastName")), likePattern);
            Predicate emailPredicate = cb.like(cb.lower(root.get("email")), likePattern);
            Predicate mobilePredicate = cb.like(cb.lower(root.get("mobile")), likePattern);

            return cb.or(usernamePredicate, firstNamePredicate, lastNamePredicate, emailPredicate, mobilePredicate);
        };
    }
}