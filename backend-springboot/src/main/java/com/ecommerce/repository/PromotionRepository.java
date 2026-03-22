package com.ecommerce.repository;

import com.ecommerce.entity.Promotion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long>, JpaSpecificationExecutor<Promotion> {

    Optional<Promotion> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query("SELECT p FROM Promotion p WHERE p.isActive = true AND p.startDate <= :now AND p.endDate >= :now")
    List<Promotion> findActivePromotions(@Param("now") LocalDateTime now);

    Page<Promotion> findByShopId(UUID shopId, Pageable pageable);

    @Query("SELECT p FROM Promotion p WHERE p.isActive = true AND p.startDate <= :now AND p.endDate >= :now AND p.isStackable = true")
    List<Promotion> findActiveStackablePromotions(@Param("now") LocalDateTime now);

    @Query("SELECT p FROM Promotion p JOIN p.applicableProducts prod WHERE prod.id = :productId AND p.isActive = true AND p.startDate <= :now AND p.endDate >= :now")
    List<Promotion> findActivePromotionsForProduct(@Param("productId") UUID productId, @Param("now") LocalDateTime now);

    @Query("SELECT p FROM Promotion p JOIN p.applicableCategories cat WHERE cat.id = :categoryId AND p.isActive = true AND p.startDate <= :now AND p.endDate >= :now")
    List<Promotion> findActivePromotionsForCategory(@Param("categoryId") UUID categoryId, @Param("now") LocalDateTime now);

    @Query("SELECT p FROM Promotion p WHERE p.isActive = true AND p.endDate BETWEEN :start AND :end")
    List<Promotion> findExpiringPromotions(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT p FROM Promotion p WHERE p.type = :type AND p.isActive = true")
    List<Promotion> findByType(@Param("type") Promotion.PromotionType type);
}