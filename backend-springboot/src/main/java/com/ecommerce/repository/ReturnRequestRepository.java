package com.ecommerce.repository;

import com.ecommerce.entity.ReturnRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Optional;

@Repository
public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long>, JpaSpecificationExecutor<ReturnRequest> {

    Optional<ReturnRequest> findByReturnNumber(String returnNumber);

    boolean existsByReturnNumber(String returnNumber);

    Page<ReturnRequest> findByUserId(UUID userId, Pageable pageable);

    Page<ReturnRequest> findByOrderId(UUID orderId, Pageable pageable);

    Page<ReturnRequest> findByStatus(ReturnRequest.ReturnStatus status, Pageable pageable);

    @Query("SELECT rr FROM ReturnRequest rr WHERE rr.order.shop.id = :shopId")
    Page<ReturnRequest> findByShopId(@Param("shopId") UUID shopId, Pageable pageable);

    @Query("SELECT COUNT(rr) FROM ReturnRequest rr WHERE rr.status = :status")
    long countByStatus(@Param("status") ReturnRequest.ReturnStatus status);

    @Query("SELECT SUM(rr.refundAmount) FROM ReturnRequest rr WHERE rr.status = 'REFUNDED' AND rr.refundedAt BETWEEN :start AND :end")
    BigDecimal getTotalRefundedAmountInPeriod(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT rr FROM ReturnRequest rr WHERE rr.status = 'PENDING' AND rr.createdAt < :cutoff")
    java.util.List<ReturnRequest> findStaleReturnRequests(@Param("cutoff") LocalDateTime cutoff);
}