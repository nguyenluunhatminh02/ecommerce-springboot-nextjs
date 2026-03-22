package com.ecommerce.repository;

import com.ecommerce.entity.WarehouseStock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WarehouseStockRepository extends JpaRepository<WarehouseStock, Long>, JpaSpecificationExecutor<WarehouseStock> {

    Optional<WarehouseStock> findByWarehouseIdAndProductId(Long warehouseId, UUID productId);

    Optional<WarehouseStock> findByWarehouseIdAndProductVariantId(Long warehouseId, UUID productVariantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ws FROM WarehouseStock ws WHERE ws.warehouse.id = :warehouseId AND ws.product.id = :productId")
    Optional<WarehouseStock> findAndLockByWarehouseAndProduct(@Param("warehouseId") Long warehouseId, @Param("productId") UUID productId);

    List<WarehouseStock> findByProductId(UUID productId);

    List<WarehouseStock> findByWarehouseId(Long warehouseId);

    Page<WarehouseStock> findByWarehouseId(Long warehouseId, Pageable pageable);

    @Query("SELECT ws FROM WarehouseStock ws WHERE ws.warehouse.id = :warehouseId AND ws.quantity - ws.reservedQuantity <= ws.minStockLevel")
    List<WarehouseStock> findLowStockItems(@Param("warehouseId") Long warehouseId);

    @Query("SELECT ws FROM WarehouseStock ws WHERE ws.quantity - ws.reservedQuantity <= ws.reorderPoint AND ws.isActive = true")
    List<WarehouseStock> findItemsNeedingReorder();

    @Query("SELECT ws FROM WarehouseStock ws WHERE ws.quantity - ws.reservedQuantity <= 0 AND ws.isActive = true")
    List<WarehouseStock> findOutOfStockItems();

    @Query("SELECT SUM(ws.quantity - ws.reservedQuantity) FROM WarehouseStock ws WHERE ws.product.id = :productId AND ws.isActive = true")
    Integer getTotalAvailableQuantity(@Param("productId") UUID productId);

    @Query("SELECT ws FROM WarehouseStock ws WHERE ws.product.id = :productId AND ws.quantity - ws.reservedQuantity > 0 AND ws.isActive = true ORDER BY ws.quantity DESC")
    List<WarehouseStock> findAvailableStockByProduct(@Param("productId") UUID productId);
}
