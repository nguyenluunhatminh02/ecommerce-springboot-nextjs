package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.entity.BlogCategory;
import com.ecommerce.entity.BlogPost;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/blog")
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;

    // ==================== Posts ====================

    @PostMapping("/posts")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BlogPost>> createPost(
            @CurrentUser UserPrincipal principal,
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String excerpt,
            @RequestParam(required = false) String featuredImage,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) String metaTitle,
            @RequestParam(required = false) String metaDescription) {
        BlogPost post = blogService.createPost(principal.getId(), title, content, excerpt,
                featuredImage, categoryId, metaTitle, metaDescription);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Post created", post));
    }

    @PutMapping("/posts/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BlogPost>> updatePost(
            @PathVariable UUID id,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String excerpt,
            @RequestParam(required = false) String featuredImage,
            @RequestParam(required = false) UUID categoryId) {
        return ResponseEntity.ok(ApiResponse.success(
                blogService.updatePost(id, title, content, excerpt, featuredImage, categoryId)));
    }

    @PutMapping("/posts/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> publishPost(@PathVariable UUID id) {
        blogService.publishPost(id);
        return ResponseEntity.ok(ApiResponse.success("Post published", null));
    }

    @PutMapping("/posts/{id}/unpublish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> unpublishPost(@PathVariable UUID id) {
        blogService.unpublishPost(id);
        return ResponseEntity.ok(ApiResponse.success("Post unpublished", null));
    }

    @GetMapping("/posts/slug/{slug}")
    public ResponseEntity<ApiResponse<BlogPost>> getPostBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(blogService.getPostBySlug(slug)));
    }

    @GetMapping("/posts/{id}")
    public ResponseEntity<ApiResponse<BlogPost>> getPostById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(blogService.getPostById(id)));
    }

    @GetMapping("/posts")
    public ResponseEntity<ApiResponse<Page<BlogPost>>> getPublishedPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                blogService.getPublishedPosts(PageRequest.of(page, size))));
    }

    @GetMapping("/posts/category/{categoryId}")
    public ResponseEntity<ApiResponse<Page<BlogPost>>> getPostsByCategory(
            @PathVariable UUID categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                blogService.getPostsByCategory(categoryId, PageRequest.of(page, size))));
    }

    @GetMapping("/posts/search")
    public ResponseEntity<ApiResponse<Page<BlogPost>>> searchPosts(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                blogService.searchPosts(keyword, PageRequest.of(page, size))));
    }

    @GetMapping("/posts/featured")
    public ResponseEntity<ApiResponse<List<BlogPost>>> getFeaturedPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                blogService.getFeaturedPosts(PageRequest.of(page, size))));
    }

    @GetMapping("/posts/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<BlogPost>>> getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                blogService.getAllPosts(PageRequest.of(page, size))));
    }

    @PutMapping("/posts/{id}/toggle-featured")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> toggleFeatured(@PathVariable UUID id) {
        blogService.toggleFeatured(id);
        return ResponseEntity.ok(ApiResponse.success("Featured status toggled", null));
    }

    @DeleteMapping("/posts/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deletePost(@PathVariable UUID id) {
        blogService.deletePost(id);
        return ResponseEntity.ok(ApiResponse.success("Post deleted", null));
    }

    // ==================== Categories ====================

    @PostMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BlogCategory>> createCategory(
            @RequestParam String name,
            @RequestParam(required = false) String description) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(blogService.createBlogCategory(name, description)));
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BlogCategory>> updateCategory(
            @PathVariable UUID id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description) {
        return ResponseEntity.ok(ApiResponse.success(blogService.updateBlogCategory(id, name, description)));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<BlogCategory>>> getAllCategories() {
        return ResponseEntity.ok(ApiResponse.success(blogService.getAllBlogCategories()));
    }

    @DeleteMapping("/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable UUID id) {
        blogService.deleteBlogCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Blog category deleted", null));
    }
}
