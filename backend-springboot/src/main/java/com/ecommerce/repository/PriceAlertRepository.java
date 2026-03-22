package com.ecommerce.repository;

import com.ecommerce.entity.PriceAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Repository
public interface PriceAlertRepository extends JpaRepository<PriceAlert, Long> {

    Page<PriceAlert> findByUserId(UUID userId, Pageable pageable);

    List<PriceAlert> findByProductIdAndStatus(UUID productId, PriceAlert.AlertStatus status);

    Optional<PriceAlert> findByUserIdAndProductIdAndStatus(UUID userId, UUID productId, PriceAlert.AlertStatus status);

    @Query("SELECT pa FROM PriceAlert pa WHERE pa.status = 'ACTIVE' AND pa.product.id = :productId")
    List<PriceAlert> findActiveAlertsByProduct(@Param("productId") UUID productId);

    @Query("SELECT COUNT(pa) FROM PriceAlert pa WHERE pa.user.id = :userId AND pa.status = 'ACTIVE'")
    long countActiveAlertsByUser(@Param("userId") UUID userId);
}