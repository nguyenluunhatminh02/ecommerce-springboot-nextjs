package com.ecommerce.repository;

import com.ecommerce.entity.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long>, JpaSpecificationExecutor<Warehouse> {

    Optional<Warehouse> findByCode(String code);

    boolean existsByCode(String code);

    List<Warehouse> findByIsActiveTrue();

    List<Warehouse> findByShopIdAndIsActiveTrue(UUID shopId);

    Page<Warehouse> findByShopId(UUID shopId, Pageable pageable);

    Optional<Warehouse> findByIsPrimaryTrueAndShopId(UUID shopId);

    @Query("SELECT w FROM Warehouse w WHERE w.isActive = true AND " +
           "w.usedCapacity < w.totalCapacity ORDER BY " +
           "(6371 * acos(cos(radians(:lat)) * cos(radians(w.latitude)) * " +
           "cos(radians(w.longitude) - radians(:lng)) + sin(radians(:lat)) * " +
           "sin(radians(w.latitude)))) ASC")
    List<Warehouse> findNearestAvailableWarehouses(@Param("lat") Double latitude, @Param("lng") Double longitude);

    @Query("SELECT w FROM Warehouse w WHERE w.isActive = true AND " +
           "((w.totalCapacity - w.usedCapacity) / w.totalCapacity) * 100 < :threshold")
    List<Warehouse> findWarehousesNearCapacity(@Param("threshold") Double threshold);

    @Query("SELECT COUNT(w) FROM Warehouse w WHERE w.shop.id = :shopId AND w.isActive = true")
    long countActiveByShopId(@Param("shopId") UUID shopId);
}