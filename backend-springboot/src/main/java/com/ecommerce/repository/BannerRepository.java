package com.ecommerce.repository;

import com.ecommerce.entity.Banner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface BannerRepository extends JpaRepository<Banner, UUID> {
    List<Banner> findByPositionAndIsActiveTrueAndIsDeletedFalseOrderBySortOrderAsc(String position);
    Page<Banner> findByIsDeletedFalse(Pageable pageable);

    @Query("SELECT b FROM Banner b WHERE b.position = :position AND b.isActive = true AND b.isDeleted = false " +
           "AND (b.startsAt IS NULL OR b.startsAt <= :now) AND (b.expiresAt IS NULL OR b.expiresAt >= :now) " +
           "ORDER BY b.sortOrder ASC")
    List<Banner> findActiveBanners(@Param("position") String position, @Param("now") LocalDateTime now);
}
