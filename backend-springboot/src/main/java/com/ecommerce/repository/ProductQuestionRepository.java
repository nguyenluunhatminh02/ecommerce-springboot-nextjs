package com.ecommerce.repository;

import com.ecommerce.entity.ProductQuestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.util.List;

@Repository
public interface ProductQuestionRepository extends JpaRepository<ProductQuestion, Long> {

    Page<ProductQuestion> findByProductIdAndStatus(UUID productId, ProductQuestion.QuestionStatus status, Pageable pageable);

    Page<ProductQuestion> findByUserId(UUID userId, Pageable pageable);

    Page<ProductQuestion> findByStatus(ProductQuestion.QuestionStatus status, Pageable pageable);

    @Query("SELECT COUNT(pq) FROM ProductQuestion pq WHERE pq.status = 'PENDING'")
    long countPendingQuestions();

    @Query("SELECT pq FROM ProductQuestion pq WHERE pq.product.id = :productId AND pq.isFeatured = true AND pq.status = 'ANSWERED' ORDER BY pq.upvoteCount DESC")
    List<ProductQuestion> findFeaturedQuestions(@Param("productId") UUID productId);
}