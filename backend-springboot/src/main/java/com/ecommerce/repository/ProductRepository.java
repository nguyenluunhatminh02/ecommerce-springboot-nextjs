package com.ecommerce.repository;

import com.ecommerce.entity.Product;
import com.ecommerce.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {

    Optional<Product> findBySlug(String slug);

    Optional<Product> findBySlugAndIsDeletedFalse(String slug);

    Optional<Product> findBySku(String sku);

    Optional<Product> findByIdAndIsDeletedFalse(UUID id);

    @Query("SELECT p FROM Product p WHERE p.isDeleted = false AND p.slug LIKE CONCAT('%', :keyword, '%')")
    List<Product> findBySlugContaining(@Param("keyword") String keyword);

    boolean existsBySlug(String slug);

    boolean existsBySku(String sku);

    Page<Product> findByStatusAndIsDeletedFalse(ProductStatus status, Pageable pageable);

    Page<Product> findByCategoryIdAndStatusAndIsDeletedFalse(UUID categoryId, ProductStatus status, Pageable pageable);

    Page<Product> findByShopIdAndIsDeletedFalse(UUID shopId, Pageable pageable);

    Page<Product> findByBrandIdAndStatusAndIsDeletedFalse(UUID brandId, ProductStatus status, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.isDeleted = false AND p.status = 'ACTIVE' AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.sku) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Product> searchProducts(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.isDeleted = false AND p.status = 'ACTIVE' AND p.isFeatured = true")
    Page<Product> findFeaturedProducts(Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.isDeleted = false AND p.status = 'ACTIVE' " +
           "ORDER BY p.totalSold DESC")
    Page<Product> findBestSellingProducts(Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.isDeleted = false AND p.status = 'ACTIVE' " +
           "ORDER BY p.createdAt DESC")
    Page<Product> findNewArrivals(Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.isDeleted = false AND p.status = 'ACTIVE' " +
           "AND p.compareAtPrice IS NOT NULL AND p.compareAtPrice > p.price " +
           "ORDER BY (p.compareAtPrice - p.price) / p.compareAtPrice DESC")
    Page<Product> findDealsProducts(Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.isDeleted = false AND p.status = 'ACTIVE' " +
           "AND p.category.id IN (SELECT p2.category.id FROM Product p2 WHERE p2.id = :productId) " +
           "AND p.id != :productId")
    Page<Product> findRelatedProducts(@Param("productId") UUID productId, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.isDeleted = false AND p.quantity <= p.lowStockThreshold AND p.status = 'ACTIVE'")
    List<Product> findLowStockProducts();

    @Query("SELECT COUNT(p) FROM Product p WHERE p.isDeleted = false AND p.status = :status")
    long countByStatus(@Param("status") ProductStatus status);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.isDeleted = false AND p.status = 'ACTIVE' AND p.shop.id = :shopId")
    long countByShopId(@Param("shopId") UUID shopId);

    @Query(value = "SELECT COUNT(*) FROM products p JOIN categories c ON p.category_id = c.id " +
           "WHERE p.is_deleted = false AND p.status = 'ACTIVE' " +
           "AND (c.id = :categoryId OR c.parent_id = :categoryId)", nativeQuery = true)
    long countByCategoryIdIncludingChildren(@Param("categoryId") UUID categoryId);

    @Modifying
    @Query("UPDATE Product p SET p.viewCount = p.viewCount + 1 WHERE p.id = :productId")
    void incrementViewCount(@Param("productId") UUID productId);

    @Modifying
    @Query("UPDATE Product p SET p.totalSold = p.totalSold + :quantity WHERE p.id = :productId")
    void incrementTotalSold(@Param("productId") UUID productId, @Param("quantity") int quantity);

    @Modifying
    @Query("UPDATE Product p SET p.quantity = p.quantity - :quantity WHERE p.id = :productId AND p.quantity >= :quantity")
    int decrementQuantity(@Param("productId") UUID productId, @Param("quantity") int quantity);

       @Modifying
       @Query("UPDATE Product p SET p.quantity = p.quantity + :quantity WHERE p.id = :productId")
       int incrementQuantity(@Param("productId") UUID productId, @Param("quantity") int quantity);

    @Modifying
    @Query("UPDATE Product p SET p.averageRating = :rating, p.totalReviews = :totalReviews WHERE p.id = :productId")
    void updateRating(@Param("productId") UUID productId, @Param("rating") BigDecimal rating, @Param("totalReviews") int totalReviews);
}
