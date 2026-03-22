package com.ecommerce.specification;

import com.ecommerce.entity.User;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserSpecification {

    public static Specification<User> withFilters(
            String search, String role, Boolean active, Boolean verified,
            LocalDateTime startDate, LocalDateTime endDate,
            String provider) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("fullName")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern),
                        cb.like(cb.lower(root.get("phone")), pattern),
                        cb.like(cb.lower(root.get("username")), pattern)
                ));
            }

            if (StringUtils.hasText(role)) {
                predicates.add(cb.equal(root.get("role"), role));
            }

            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }

            if (verified != null) {
                predicates.add(cb.equal(root.get("emailVerified"), verified));
            }

            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startDate));
            }

            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endDate));
            }

            if (StringUtils.hasText(provider)) {
                predicates.add(cb.equal(root.get("provider"), provider));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<User> byRole(String role) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(role)) return null;
            return cb.equal(root.get("role"), role);
        };
    }

    public static Specification<User> isActive() {
        return (root, query, cb) -> cb.equal(root.get("active"), true);
    }

    public static Specification<User> isVerified() {
        return (root, query, cb) -> cb.equal(root.get("emailVerified"), true);
    }

    public static Specification<User> registeredBetween(LocalDateTime start, LocalDateTime end) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (start != null) predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), start));
            if (end != null) predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), end));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<User> searchByKeyword(String keyword) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(keyword)) return null;
            String pattern = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("fullName")), pattern),
                    cb.like(cb.lower(root.get("email")), pattern)
            );
        };
    }

    public static Specification<User> hasOrders() {
        return (root, query, cb) -> {
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<?> orderRoot = subquery.from(com.ecommerce.entity.Order.class);
            subquery.select(cb.count(orderRoot));
            subquery.where(cb.equal(orderRoot.get("user"), root));
            return cb.greaterThan(subquery, 0L);
        };
    }

    public static Specification<User> hasNoOrders() {
        return (root, query, cb) -> {
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<?> orderRoot = subquery.from(com.ecommerce.entity.Order.class);
            subquery.select(cb.count(orderRoot));
            subquery.where(cb.equal(orderRoot.get("user"), root));
            return cb.equal(subquery, 0L);
        };
    }

    public static Specification<User> lastLoginBefore(LocalDateTime date) {
        return (root, query, cb) -> {
            if (date == null) return null;
            return cb.lessThanOrEqualTo(root.get("lastLoginAt"), date);
        };
    }
}
