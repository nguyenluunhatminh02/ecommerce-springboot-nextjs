package com.ecommerce.repository;

import com.ecommerce.entity.BlogComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BlogCommentRepository extends JpaRepository<BlogComment, Long> {
    Page<BlogComment> findByBlogPostIdAndParentIsNull(UUID blogPostId, Pageable pageable);
    List<BlogComment> findByParentId(Long parentId);
    Page<BlogComment> findByUserId(UUID userId, Pageable pageable);

    @Query("SELECT COUNT(c) FROM BlogComment c WHERE c.blogPost.id = :postId AND c.status = 'APPROVED'")
    long countApprovedByPostId(@Param("postId") UUID postId);
}
