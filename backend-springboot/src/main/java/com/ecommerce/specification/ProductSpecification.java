package com.ecommerce.specification;

import com.ecommerce.entity.Product;
import com.ecommerce.enums.ProductStatus;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProductSpecification {

    public static Specification<Product> isNotDeleted() {
        return (root, query, cb) -> cb.equal(root.get("isDeleted"), false);
    }

    public static Specification<Product> hasStatus(ProductStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Product> isActive() {
        return (root, query, cb) -> cb.and(
                cb.equal(root.get("isDeleted"), false),
                cb.equal(root.get("status"), ProductStatus.ACTIVE)
        );
    }

    public static Specification<Product> isFeatured() {
        return (root, query, cb) -> cb.equal(root.get("isFeatured"), true);
    }

    public static Specification<Product> byCategory(UUID categoryId) {
        return (root, query, cb) -> {
            if (categoryId == null) return null;
            // Match products in this category OR in any child category
            return cb.or(
                    cb.equal(root.get("category").get("id"), categoryId),
                    cb.equal(root.get("category").get("parent").get("id"), categoryId)
            );
        };
    }

    public static Specification<Product> byBrand(UUID brandId) {
        return (root, query, cb) -> {
            if (brandId == null) return null;
            return cb.equal(root.get("brand").get("id"), brandId);
        };
    }

    public static Specification<Product> byShop(UUID shopId) {
        return (root, query, cb) -> {
            if (shopId == null) return null;
            return cb.equal(root.get("shop").get("id"), shopId);
        };
    }

    public static Specification<Product> priceBetween(BigDecimal min, BigDecimal max) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (min != null) predicates.add(cb.greaterThanOrEqualTo(root.get("price"), min));
            if (max != null) predicates.add(cb.lessThanOrEqualTo(root.get("price"), max));
            if (predicates.isEmpty()) return null;
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Product> hasMinimumRating(Double rating) {
        return (root, query, cb) -> {
            if (rating == null) return null;
            return cb.greaterThanOrEqualTo(root.get("averageRating"), BigDecimal.valueOf(rating));
        };
    }

    public static Specification<Product> searchByKeyword(String keyword) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(keyword)) return null;
            String pattern = "%" + keyword.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern),
                    cb.like(cb.lower(root.get("sku")), pattern)
            );
        };
    }

    public static Specification<Product> isInStock() {
        return (root, query, cb) -> cb.greaterThan(root.get("quantity"), 0);
    }

    public static Specification<Product> isOnSale() {
        return (root, query, cb) -> cb.and(
                cb.isNotNull(root.get("compareAtPrice")),
                cb.greaterThan(root.get("compareAtPrice"), root.get("price"))
        );
    }

    public static Specification<Product> createdAfter(LocalDateTime date) {
        return (root, query, cb) -> {
            if (date == null) return null;
            return cb.greaterThanOrEqualTo(root.get("createdAt"), date);
        };
    }

    public static Specification<Product> hasTags(List<String> tagNames) {
        return (root, query, cb) -> {
            if (tagNames == null || tagNames.isEmpty()) return null;
            Join<Object, Object> tagJoin = root.join("tags", JoinType.LEFT);
            if (query != null) query.distinct(true);
            return tagJoin.get("name").in(tagNames);
        };
    }
}
