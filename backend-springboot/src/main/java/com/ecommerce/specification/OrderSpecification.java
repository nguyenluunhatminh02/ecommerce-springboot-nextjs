package com.ecommerce.specification;

import com.ecommerce.entity.Order;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderSpecification {

    public static Specification<Order> withFilters(
            Long userId, Long shopId, String status, String paymentStatus,
            LocalDateTime startDate, LocalDateTime endDate,
            BigDecimal minTotal, BigDecimal maxTotal,
            String search, String shippingMethod) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (userId != null) {
                predicates.add(cb.equal(root.get("user").get("id"), userId));
            }

            if (shopId != null) {
                predicates.add(cb.equal(root.get("shop").get("id"), shopId));
            }

            if (StringUtils.hasText(status)) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (StringUtils.hasText(paymentStatus)) {
                predicates.add(cb.equal(root.get("paymentStatus"), paymentStatus));
            }

            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startDate));
            }

            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endDate));
            }

            if (minTotal != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalAmount"), minTotal));
            }

            if (maxTotal != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("totalAmount"), maxTotal));
            }

            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("orderNumber")), pattern),
                        cb.like(cb.lower(root.get("user").get("fullName")), pattern),
                        cb.like(cb.lower(root.get("user").get("email")), pattern),
                        cb.like(cb.lower(root.get("shippingAddress")), pattern)
                ));
            }

            if (StringUtils.hasText(shippingMethod)) {
                predicates.add(cb.equal(root.get("shippingMethod"), shippingMethod));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Order> byUser(Long userId) {
        return (root, query, cb) -> {
            if (userId == null) return null;
            return cb.equal(root.get("user").get("id"), userId);
        };
    }

    public static Specification<Order> byShop(Long shopId) {
        return (root, query, cb) -> {
            if (shopId == null) return null;
            return cb.equal(root.get("shop").get("id"), shopId);
        };
    }

    public static Specification<Order> byStatus(String status) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(status)) return null;
            return cb.equal(root.get("status"), status);
        };
    }

    public static Specification<Order> createdBetween(LocalDateTime start, LocalDateTime end) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (start != null) predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), start));
            if (end != null) predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), end));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Order> totalBetween(BigDecimal min, BigDecimal max) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (min != null) predicates.add(cb.greaterThanOrEqualTo(root.get("totalAmount"), min));
            if (max != null) predicates.add(cb.lessThanOrEqualTo(root.get("totalAmount"), max));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Order> isPaid() {
        return (root, query, cb) -> cb.equal(root.get("paymentStatus"), "PAID");
    }

    public static Specification<Order> isNotCancelled() {
        return (root, query, cb) -> cb.notEqual(root.get("status"), "CANCELLED");
    }

    public static Specification<Order> hasItemWithProduct(Long productId) {
        return (root, query, cb) -> {
            if (productId == null) return null;
            Join<Object, Object> itemJoin = root.join("items", JoinType.INNER);
            return cb.equal(itemJoin.get("product").get("id"), productId);
        };
    }

    public static Specification<Order> searchByKeyword(String keyword) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(keyword)) return null;
            String pattern = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("orderNumber")), pattern),
                    cb.like(cb.lower(root.get("notes")), pattern)
            );
        };
    }
}
