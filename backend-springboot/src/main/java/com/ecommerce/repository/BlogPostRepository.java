package com.ecommerce.repository;

import com.ecommerce.entity.BlogPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BlogPostRepository extends JpaRepository<BlogPost, UUID> {
    Optional<BlogPost> findBySlug(String slug);

    @EntityGraph(attributePaths = {"author", "category"})
    Optional<BlogPost> findBySlugAndIsPublishedTrueAndIsDeletedFalse(String slug);

    boolean existsBySlug(String slug);

    @EntityGraph(attributePaths = {"author", "category"})
    Page<BlogPost> findByIsPublishedTrueAndIsDeletedFalseOrderByPublishedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"author", "category"})
    Page<BlogPost> findByIsDeletedFalse(Pageable pageable);

    @EntityGraph(attributePaths = {"author", "category"})
    Page<BlogPost> findByIsPublishedTrue(Pageable pageable);

    @EntityGraph(attributePaths = {"author", "category"})
    Page<BlogPost> findByAuthorId(UUID authorId, Pageable pageable);

    @EntityGraph(attributePaths = {"author", "category"})
    Page<BlogPost> findByCategoryIdAndIsPublishedTrueAndIsDeletedFalse(UUID categoryId, Pageable pageable);

    @EntityGraph(attributePaths = {"author", "category"})
    @Query("SELECT bp FROM BlogPost bp WHERE bp.isPublished = true AND " +
           "(LOWER(bp.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(bp.content) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<BlogPost> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @EntityGraph(attributePaths = {"author", "category"})
    @Query("SELECT bp FROM BlogPost bp WHERE bp.isFeatured = true AND bp.isPublished = true")
    List<BlogPost> findFeaturedPosts(Pageable pageable);

    @Modifying
    @Query("UPDATE BlogPost bp SET bp.viewCount = bp.viewCount + 1 WHERE bp.id = :postId")
    void incrementViewCount(@Param("postId") UUID postId);
}
