package com.ecommerce.repository;

import com.ecommerce.entity.FlashSale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Repository
public interface FlashSaleRepository extends JpaRepository<FlashSale, Long> {

    Optional<FlashSale> findBySlug(String slug);

    @Query("SELECT fs FROM FlashSale fs WHERE fs.isActive = true AND fs.startTime <= :now AND fs.endTime >= :now")
    List<FlashSale> findActiveFlashSales(@Param("now") LocalDateTime now);

    @Query("SELECT fs FROM FlashSale fs WHERE fs.isActive = true AND fs.startTime > :now ORDER BY fs.startTime ASC")
    List<FlashSale> findUpcomingFlashSales(@Param("now") LocalDateTime now);

    @Query("SELECT fs FROM FlashSale fs WHERE fs.endTime < :now ORDER BY fs.endTime DESC")
    Page<FlashSale> findEndedFlashSales(@Param("now") LocalDateTime now, Pageable pageable);

    Page<FlashSale> findByShopId(UUID shopId, Pageable pageable);

    @Query("SELECT fs FROM FlashSale fs WHERE fs.status = :status")
    Page<FlashSale> findByStatus(@Param("status") FlashSale.FlashSaleStatus status, Pageable pageable);
}
