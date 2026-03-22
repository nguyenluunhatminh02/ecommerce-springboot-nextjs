package com.ecommerce.repository;

import com.ecommerce.entity.Shop;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShopRepository extends JpaRepository<Shop, UUID>, JpaSpecificationExecutor<Shop> {
    Optional<Shop> findBySlug(String slug);
    Optional<Shop> findBySlugAndIsDeletedFalse(String slug);
    Optional<Shop> findByIdAndIsDeletedFalse(UUID id);
    Optional<Shop> findByUserId(UUID userId);
    Optional<Shop> findByNameIgnoreCase(String name);
    boolean existsBySlug(String slug);
    boolean existsByUserId(UUID userId);
    boolean existsByNameIgnoreCase(String name);
    Page<Shop> findByIsActiveTrueAndIsDeletedFalse(Pageable pageable);
    Page<Shop> findByIsVerifiedTrueAndIsActiveTrueAndIsDeletedFalse(Pageable pageable);
    List<Shop> findByIsFeaturedTrueAndIsActiveTrueAndIsDeletedFalse();

    @Query("SELECT s FROM Shop s WHERE s.isActive = true AND s.isDeleted = false AND " +
           "(LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(s.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Shop> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT s FROM Shop s WHERE s.isActive = true AND s.isDeleted = false ORDER BY s.totalOrders DESC")
    List<Shop> findTopShops(Pageable pageable);
}
