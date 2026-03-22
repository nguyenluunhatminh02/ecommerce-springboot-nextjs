package com.ecommerce.repository;

import com.ecommerce.entity.Coupon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, UUID> {
    Optional<Coupon> findByCode(String code);
    Optional<Coupon> findByCodeAndIsActiveTrueAndIsDeletedFalse(String code);
    Optional<Coupon> findByCodeAndIsActiveTrue(String code);
    boolean existsByCode(String code);
    List<Coupon> findByIsActiveTrue();
    Page<Coupon> findByIsDeletedFalse(Pageable pageable);
    Page<Coupon> findByShopIdAndIsDeletedFalse(UUID shopId, Pageable pageable);
    Page<Coupon> findByShopId(UUID shopId, Pageable pageable);
    List<Coupon> findByIsActiveTrueAndIsPublicTrueAndIsDeletedFalse();

    @Query("SELECT c FROM Coupon c WHERE c.isActive = true AND c.startsAt <= :now AND c.expiresAt >= :now")
    List<Coupon> findActiveCoupons(@Param("now") LocalDateTime now);

    @Query("SELECT c FROM Coupon c WHERE c.isActive = true AND c.isPublic = true AND c.startsAt <= :now AND c.expiresAt >= :now")
    Page<Coupon> findPublicActiveCoupons(@Param("now") LocalDateTime now, Pageable pageable);

    @Modifying
    @Query("UPDATE Coupon c SET c.usedCount = c.usedCount + 1 WHERE c.id = :couponId")
    void incrementUsageCount(@Param("couponId") UUID couponId);
}
