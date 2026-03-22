package com.ecommerce.repository;

import java.util.UUID;

import com.ecommerce.entity.Faq;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FaqRepository extends JpaRepository<Faq, Long> {

    List<Faq> findByIsActiveTrueOrderBySortOrderAsc();

    Page<Faq> findByCategoryIdAndIsActiveTrue(Long categoryId, Pageable pageable);

    List<Faq> findByIsFeaturedTrueAndIsActiveTrue();

    @Query("SELECT f FROM Faq f WHERE f.isActive = true AND (LOWER(f.question) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(f.answer) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Faq> search(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT f FROM Faq f WHERE f.isActive = true ORDER BY f.viewCount DESC")
    Page<Faq> findMostViewed(Pageable pageable);
}
