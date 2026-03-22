package com.ecommerce.repository;

import com.ecommerce.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    Optional<Category> findBySlug(String slug);
    Optional<Category> findBySlugAndIsDeletedFalse(String slug);
    Optional<Category> findByIdAndIsDeletedFalse(UUID id);
    Optional<Category> findByNameIgnoreCase(String name);
    boolean existsBySlug(String slug);
    boolean existsByNameIgnoreCase(String name);

    List<Category> findByParentIsNullAndIsActiveTrueAndIsDeletedFalseOrderBySortOrderAsc();
    List<Category> findByParentIdAndIsActiveTrueAndIsDeletedFalseOrderBySortOrderAsc(UUID parentId);
    List<Category> findByParentIdAndIsDeletedFalseOrderBySortOrderAsc(UUID parentId);
    List<Category> findByIsFeaturedTrueAndIsActiveTrueAndIsDeletedFalseOrderBySortOrderAsc();
    List<Category> findByLevelAndIsActiveTrueAndIsDeletedFalseOrderBySortOrderAsc(int level);
    
    Page<Category> findByIsDeletedFalse(Pageable pageable);

    @Query("SELECT c FROM Category c WHERE c.isDeleted = false AND c.isActive = true AND " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Category> searchCategories(@Param("keyword") String keyword);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.category.id = :categoryId AND p.isDeleted = false")
    long countProductsByCategoryId(@Param("categoryId") UUID categoryId);
}
