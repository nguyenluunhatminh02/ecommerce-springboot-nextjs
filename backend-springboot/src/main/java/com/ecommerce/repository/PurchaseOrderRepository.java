package com.ecommerce.repository;

import com.ecommerce.entity.PurchaseOrder;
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
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long>, JpaSpecificationExecutor<PurchaseOrder> {

    Optional<PurchaseOrder> findByPurchaseOrderNumber(String purchaseOrderNumber);

    boolean existsByPurchaseOrderNumber(String purchaseOrderNumber);

    Page<PurchaseOrder> findBySupplierId(Long supplierId, Pageable pageable);

    Page<PurchaseOrder> findByWarehouseId(Long warehouseId, Pageable pageable);

    Page<PurchaseOrder> findByStatus(PurchaseOrder.PurchaseOrderStatus status, Pageable pageable);

    Page<PurchaseOrder> findByShopId(UUID shopId, Pageable pageable);

    @Query("SELECT po FROM PurchaseOrder po WHERE po.shop.id = :shopId AND po.status = :status")
    Page<PurchaseOrder> findByShopIdAndStatus(@Param("shopId") UUID shopId, @Param("status") PurchaseOrder.PurchaseOrderStatus status, Pageable pageable);

    @Query("SELECT SUM(po.totalAmount) FROM PurchaseOrder po WHERE po.shop.id = :shopId AND po.status = 'COMPLETED' AND po.createdAt BETWEEN :start AND :end")
    BigDecimal getTotalPurchaseAmountInPeriod(@Param("shopId") UUID shopId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT po FROM PurchaseOrder po WHERE po.status = 'SENT' AND po.expectedDeliveryDate < :now")
    List<PurchaseOrder> findOverduePurchaseOrders(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(po) FROM PurchaseOrder po WHERE po.shop.id = :shopId AND po.status = :status")
    long countByShopIdAndStatus(@Param("shopId") UUID shopId, @Param("status") PurchaseOrder.PurchaseOrderStatus status);
}