package com.ecommerce.repository;

import com.ecommerce.entity.Brand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BrandRepository extends JpaRepository<Brand, UUID>, JpaSpecificationExecutor<Brand> {

    Optional<Brand> findBySlug(String slug);
    Optional<Brand> findBySlugAndIsDeletedFalse(String slug);
    Optional<Brand> findByName(String name);
    Optional<Brand> findByNameIgnoreCase(String name);
    boolean existsByName(String name);
    boolean existsByNameIgnoreCase(String name);
    boolean existsBySlug(String slug);
    List<Brand> findByIsActiveTrue();
    List<Brand> findByIsActiveTrueAndIsDeletedFalseOrderBySortOrderAsc();
    List<Brand> findByIsFeaturedTrueAndIsActiveTrue();
    List<Brand> findByIsFeaturedTrueAndIsActiveTrueAndIsDeletedFalse();
    Page<Brand> findByIsActiveTrue(Pageable pageable);
    Page<Brand> findByIsDeletedFalse(Pageable pageable);

    @Query("SELECT b FROM Brand b WHERE LOWER(b.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Brand> searchByName(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.brand.id = :brandId")
    long countProductsByBrandId(@Param("brandId") UUID brandId);

    @Query("SELECT b FROM Brand b WHERE b.id IN :ids")
    List<Brand> findByIdIn(List<UUID> ids);
}
