package com.ecommerce.repository;

import com.ecommerce.entity.Supplier;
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
public interface SupplierRepository extends JpaRepository<Supplier, Long>, JpaSpecificationExecutor<Supplier> {

    Optional<Supplier> findByCode(String code);

    boolean existsByCode(String code);

    List<Supplier> findByStatus(Supplier.SupplierStatus status);

    Page<Supplier> findByShopId(UUID shopId, Pageable pageable);

    @Query("SELECT s FROM Supplier s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(s.code) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Supplier> searchByNameOrCode(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT s FROM Supplier s WHERE s.status = 'ACTIVE' AND s.shop.id = :shopId ORDER BY s.rating DESC")
    List<Supplier> findTopRatedSuppliers(@Param("shopId") UUID shopId, Pageable pageable);

    @Query("SELECT s FROM Supplier s WHERE s.contractEndDate IS NOT NULL AND s.contractEndDate BETWEEN CURRENT_TIMESTAMP AND :beforeDate")
    List<Supplier> findSuppliersWithExpiringContracts(@Param("beforeDate") java.time.LocalDateTime beforeDate);
}