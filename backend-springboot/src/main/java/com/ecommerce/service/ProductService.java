package com.ecommerce.service;

import com.ecommerce.dto.request.CreateProductRequest;
import com.ecommerce.dto.request.ProductFilterRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ProductResponse;

import java.util.UUID;

public interface ProductService {
    ProductResponse createProduct(UUID shopUserId, CreateProductRequest request);
    ProductResponse updateProduct(UUID productId, UUID shopUserId, CreateProductRequest request);
    ProductResponse getProductBySlug(String slug);
    ProductResponse getProductById(UUID productId);
    PageResponse<ProductResponse> filterProducts(ProductFilterRequest filter);
    PageResponse<ProductResponse> getFeaturedProducts(int page, int size);
    PageResponse<ProductResponse> getBestSellers(int page, int size);
    PageResponse<ProductResponse> getNewArrivals(int page, int size);
    PageResponse<ProductResponse> getDeals(int page, int size);
    PageResponse<ProductResponse> getRelatedProducts(UUID productId, int size);
    PageResponse<ProductResponse> getShopProducts(UUID shopId, int page, int size);
    PageResponse<ProductResponse> searchProducts(String keyword, int page, int size);
    void publishProduct(UUID productId, UUID shopUserId);
    void deleteProduct(UUID productId, UUID shopUserId);
    void incrementViewCount(UUID productId);
}
