package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.BlogCategoryRepository;
import com.ecommerce.repository.BlogPostRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogPostRepository blogPostRepository;
    private final BlogCategoryRepository blogCategoryRepository;
    private final UserRepository userRepository;

    // ==================== Blog Posts ====================

    @Transactional
    public BlogPost createPost(UUID authorId, String title, String content, String excerpt,
                               String featuredImage, UUID categoryId,
                               String metaTitle, String metaDescription) {
        User author = userRepository.getReferenceById(authorId);

        BlogCategory category = null;
        if (categoryId != null) {
            category = blogCategoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("BlogCategory", "id", categoryId));
        }

        String slug = SlugUtil.toSlug(title);
        if (blogPostRepository.existsBySlug(slug)) {
            slug = slug + "-" + UUID.randomUUID().toString().substring(0, 8);
        }

        // BlogPost entity uses isPublished (Boolean), not status (String)
        BlogPost post = BlogPost.builder()
                .title(title.trim())
                .slug(slug)
                .content(content)
                .excerpt(excerpt)
                .featuredImage(featuredImage)
                .author(author)
                .category(category)
                .isPublished(false)
                .isFeatured(false)
                .viewCount(0L)
                .metaTitle(metaTitle != null ? metaTitle : title)
                .metaDescription(metaDescription != null ? metaDescription : excerpt)
                .build();

        post = blogPostRepository.save(post);
        log.info("Blog post created: {}", post.getTitle());
        return post;
    }

    @Transactional
    public BlogPost updatePost(UUID postId, String title, String content, String excerpt,
                               String featuredImage, UUID categoryId) {
        BlogPost post = blogPostRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("BlogPost", "id", postId));

        if (title != null) {
            post.setTitle(title.trim());
            post.setSlug(SlugUtil.toSlug(title));
        }
        if (content != null) post.setContent(content);
        if (excerpt != null) post.setExcerpt(excerpt);
        if (featuredImage != null) post.setFeaturedImage(featuredImage);

        if (categoryId != null) {
            BlogCategory category = blogCategoryRepository.findById(categoryId)
                    .orElseThrow(() -> new ResourceNotFoundException("BlogCategory", "id", categoryId));
            post.setCategory(category);
        }

        post = blogPostRepository.save(post);
        return post;
    }

    @Transactional
    public void publishPost(UUID postId) {
        BlogPost post = blogPostRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("BlogPost", "id", postId));
        post.setIsPublished(true);
        post.setPublishedAt(LocalDateTime.now());
        blogPostRepository.save(post);
    }

    @Transactional
    public void unpublishPost(UUID postId) {
        BlogPost post = blogPostRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("BlogPost", "id", postId));
        post.setIsPublished(false);
        post.setPublishedAt(null);
        blogPostRepository.save(post);
    }

    @Transactional
    public BlogPost getPostBySlug(String slug) {
        // Repo: findBySlugAndIsPublishedTrueAndIsDeletedFalse
        BlogPost post = blogPostRepository.findBySlugAndIsPublishedTrueAndIsDeletedFalse(slug)
                .orElseThrow(() -> new ResourceNotFoundException("BlogPost", "slug", slug));
        blogPostRepository.incrementViewCount(post.getId());
        return post;
    }

    @Transactional(readOnly = true)
    public BlogPost getPostById(UUID id) {
        return blogPostRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BlogPost", "id", id));
    }

    @Transactional(readOnly = true)
    public Page<BlogPost> getPublishedPosts(Pageable pageable) {
        return blogPostRepository.findByIsPublishedTrueAndIsDeletedFalseOrderByPublishedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<BlogPost> getPostsByCategory(UUID categoryId, Pageable pageable) {
        return blogPostRepository.findByCategoryIdAndIsPublishedTrueAndIsDeletedFalse(categoryId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<BlogPost> searchPosts(String keyword, Pageable pageable) {
        return blogPostRepository.searchByKeyword(keyword, pageable);
    }

    @Transactional(readOnly = true)
    public List<BlogPost> getFeaturedPosts(Pageable pageable) {
        // Repo returns List<BlogPost>
        return blogPostRepository.findFeaturedPosts(pageable);
    }

    @Transactional(readOnly = true)
    public Page<BlogPost> getAllPosts(Pageable pageable) {
        return blogPostRepository.findByIsDeletedFalse(pageable);
    }

    @Transactional
    public void deletePost(UUID postId) {
        BlogPost post = blogPostRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("BlogPost", "id", postId));
        post.setIsDeleted(true);
        blogPostRepository.save(post);
        log.info("Blog post deleted: {}", post.getTitle());
    }

    @Transactional
    public void toggleFeatured(UUID postId) {
        BlogPost post = blogPostRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("BlogPost", "id", postId));
        post.setIsFeatured(!post.getIsFeatured());
        blogPostRepository.save(post);
    }

    // ==================== Blog Categories ====================

    @Transactional
    public BlogCategory createBlogCategory(String name, String description) {
        String slug = SlugUtil.toSlug(name);

        // BlogCategory entity has: name, slug, description, isActive, sortOrder (no imageUrl)
        BlogCategory category = BlogCategory.builder()
                .name(name.trim())
                .slug(slug)
                .description(description)
                .isActive(true)
                .sortOrder(0)
                .build();

        return blogCategoryRepository.save(category);
    }

    @Transactional
    public BlogCategory updateBlogCategory(UUID id, String name, String description) {
        BlogCategory category = blogCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BlogCategory", "id", id));

        if (name != null) {
            category.setName(name.trim());
            category.setSlug(SlugUtil.toSlug(name));
        }
        if (description != null) category.setDescription(description);

        return blogCategoryRepository.save(category);
    }

    @Transactional(readOnly = true)
    public List<BlogCategory> getAllBlogCategories() {
        return blogCategoryRepository.findByIsActiveTrueAndIsDeletedFalseOrderBySortOrderAsc();
    }

    @Transactional
    public void deleteBlogCategory(UUID id) {
        blogCategoryRepository.deleteById(id);
    }
}
