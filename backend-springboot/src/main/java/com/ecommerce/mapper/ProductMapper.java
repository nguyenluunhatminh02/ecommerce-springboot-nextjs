package com.ecommerce.mapper;

import com.ecommerce.dto.response.ProductResponse;
import com.ecommerce.entity.*;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        if (product == null) return null;

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .sku(product.getSku())
                .shortDescription(product.getShortDescription())
                .description(product.getDescription())
                .price(product.getPrice())
                .compareAtPrice(product.getCompareAtPrice())
                .currency(product.getCurrency())
                .quantity(product.getQuantity())
                .lowStockThreshold(product.getLowStockThreshold())
                .weight(product.getWeight())
                .weightUnit(product.getWeightUnit())
                .status(product.getStatus() != null ? product.getStatus().name() : null)
                .isFeatured(product.getIsFeatured())
                .isDigital(product.getIsDigital())
                .requiresShipping(product.getRequiresShipping())
                .averageRating(product.getAverageRating())
                .totalReviews(product.getTotalReviews())
                .totalSold(product.getTotalSold())
                .viewCount(product.getViewCount())
                .discountPercentage(product.getDiscountPercentage())
                .metaTitle(product.getMetaTitle())
                .metaDescription(product.getMetaDescription())
                .category(mapCategory(product.getCategory()))
                .shop(mapShopSummary(product.getShop()))
                .brand(mapBrand(product.getBrand()))
                .images(mapImages(product.getImages()))
                .variants(mapVariants(product.getVariants()))
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    public List<ProductResponse> toResponseList(List<Product> products) {
        if (products == null) return Collections.emptyList();
        return products.stream().map(this::toResponse).collect(Collectors.toList());
    }

    private com.ecommerce.dto.response.CategoryResponse mapCategory(Category category) {
        if (category == null) return null;
        return com.ecommerce.dto.response.CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .build();
    }

    private ProductResponse.ShopSummaryResponse mapShopSummary(Shop shop) {
        if (shop == null) return null;
        return ProductResponse.ShopSummaryResponse.builder()
                .id(shop.getId())
                .name(shop.getName())
                .slug(shop.getSlug())
                .logoUrl(shop.getLogoUrl())
                .averageRating(shop.getAverageRating())
                .totalProducts(shop.getTotalProducts())
                .isVerified(shop.getIsVerified())
                .build();
    }

    private com.ecommerce.dto.response.BrandResponse mapBrand(Brand brand) {
        if (brand == null) return null;
        return com.ecommerce.dto.response.BrandResponse.builder()
                .id(brand.getId())
                .name(brand.getName())
                .slug(brand.getSlug())
                .build();
    }

    private List<ProductResponse.ProductImageResponse> mapImages(Collection<ProductImage> images) {
        if (images == null) return Collections.emptyList();
        return images.stream()
                .map(img -> ProductResponse.ProductImageResponse.builder()
                        .id(img.getId())
                        .url(img.getUrl())
                        .thumbnailUrl(img.getThumbnailUrl())
                        .altText(img.getAltText())
                        .sortOrder(img.getSortOrder())
                        .isPrimary(img.getIsPrimary())
                        .build())
                .collect(Collectors.toList());
    }

    private List<ProductResponse.ProductVariantResponse> mapVariants(List<ProductVariant> variants) {
        if (variants == null) return Collections.emptyList();
        return variants.stream()
                .map(v -> ProductResponse.ProductVariantResponse.builder()
                        .id(v.getId())
                        .name(v.getName())
                        .sku(v.getSku())
                        .price(v.getPrice())
                        .compareAtPrice(v.getCompareAtPrice())
                        .quantity(v.getQuantity())
                        .imageUrl(v.getImageUrl())
                        .isActive(v.getIsActive())
                        .build())
                .collect(Collectors.toList());
    }
}
