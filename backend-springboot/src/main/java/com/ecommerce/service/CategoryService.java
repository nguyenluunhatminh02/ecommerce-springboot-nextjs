package com.ecommerce.service;

import com.ecommerce.dto.request.CreateCategoryRequest;
import com.ecommerce.dto.response.CategoryResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.entity.Category;
import com.ecommerce.exception.DuplicateResourceException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Category", "name", request.getName());
        }

        String slug = SlugUtil.toSlug(request.getName());

        Category parent = null;
        if (request.getParentId() != null) {
            parent = categoryRepository.findByIdAndIsDeletedFalse(request.getParentId())
                .orElseThrow(() -> new ResourceNotFoundException("Parent category", "id", request.getParentId()));
        }

        Category category = Category.builder()
            .name(request.getName().trim())
            .slug(slug)
            .description(request.getDescription())
            .imageUrl(request.getImageUrl())
            .iconUrl(request.getIconUrl())
            .parent(parent)
            .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
            .isActive(true)
            .isFeatured(request.getIsFeatured() != null ? request.getIsFeatured() : false)
            .metaTitle(request.getMetaTitle())
            .metaDescription(request.getMetaDescription())
            .build();

        category = categoryRepository.save(category);
        log.info("Category created: {}", category.getName());
        return mapToResponse(category);
    }

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public CategoryResponse updateCategory(UUID id, CreateCategoryRequest request) {
        Category category = categoryRepository.findByIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        if (request.getName() != null && !request.getName().equals(category.getName())) {
            if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
                throw new DuplicateResourceException("Category", "name", request.getName());
            }
            category.setName(request.getName().trim());
            category.setSlug(SlugUtil.toSlug(request.getName()));
        }

        if (request.getDescription() != null) category.setDescription(request.getDescription());
        if (request.getImageUrl() != null) category.setImageUrl(request.getImageUrl());
        if (request.getIconUrl() != null) category.setIconUrl(request.getIconUrl());
        if (request.getSortOrder() != null) category.setSortOrder(request.getSortOrder());
        if (request.getIsFeatured() != null) category.setIsFeatured(request.getIsFeatured());
        if (request.getMetaTitle() != null) category.setMetaTitle(request.getMetaTitle());
        if (request.getMetaDescription() != null) category.setMetaDescription(request.getMetaDescription());

        if (request.getParentId() != null) {
            Category parent = categoryRepository.findByIdAndIsDeletedFalse(request.getParentId())
                .orElseThrow(() -> new ResourceNotFoundException("Parent category", "id", request.getParentId()));
            category.setParent(parent);
        }

        category = categoryRepository.save(category);
        log.info("Category updated: {}", category.getName());
        return mapToResponse(category);
    }

    @Cacheable(value = "categories", key = "'all-roots'")
    @Transactional(readOnly = true)
    public List<CategoryResponse> getRootCategories() {
        return categoryRepository.findByParentIsNullAndIsActiveTrueAndIsDeletedFalseOrderBySortOrderAsc().stream()
            .map(this::mapToResponseWithChildren)
            .collect(Collectors.toList());
    }

    @Cacheable(value = "categories", key = "#slug")
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryBySlug(String slug) {
        Category category = categoryRepository.findBySlugAndIsDeletedFalse(slug)
            .orElseThrow(() -> new ResourceNotFoundException("Category", "slug", slug));
        return mapToResponseWithChildren(category);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(UUID id) {
        Category category = categoryRepository.findByIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        return mapToResponseWithChildren(category);
    }

    @Cacheable(value = "categories", key = "'featured'")
    @Transactional(readOnly = true)
    public List<CategoryResponse> getFeaturedCategories() {
        return categoryRepository.findByIsFeaturedTrueAndIsActiveTrueAndIsDeletedFalseOrderBySortOrderAsc().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PageResponse<CategoryResponse> getAllCategories(Pageable pageable) {
        Page<Category> page = categoryRepository.findByIsDeletedFalse(pageable);
        return PageResponse.<CategoryResponse>builder()
            .content(page.getContent().stream().map(this::mapToResponse).toList())
            .page(page.getNumber())
            .size(page.getSize())
            .totalElements(page.getTotalElements())
            .totalPages(page.getTotalPages())
            .first(page.isFirst())
            .last(page.isLast())
            .hasNext(page.hasNext())
            .hasPrevious(page.hasPrevious())
            .build();
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getSubCategories(UUID parentId) {
        return categoryRepository.findByParentIdAndIsDeletedFalseOrderBySortOrderAsc(parentId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public void deleteCategory(UUID id) {
        Category category = categoryRepository.findByIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        category.setIsDeleted(true);
        category.setIsActive(false);
        categoryRepository.save(category);
        log.info("Category soft-deleted: {}", category.getName());
    }

    @Transactional
    @CacheEvict(value = "categories", allEntries = true)
    public void toggleCategoryStatus(UUID id) {
        Category category = categoryRepository.findByIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        category.setIsActive(!category.getIsActive());
        categoryRepository.save(category);
    }

    private CategoryResponse mapToResponse(Category category) {
        long totalCount = productRepository.countByCategoryIdIncludingChildren(category.getId());
        log.info("Category '{}' (id={}) productCount={}", category.getName(), category.getId(), totalCount);
        return CategoryResponse.builder()
            .id(category.getId())
            .name(category.getName())
            .slug(category.getSlug())
            .description(category.getDescription())
            .imageUrl(category.getImageUrl())
            .iconUrl(category.getIconUrl())
            .isFeatured(category.getIsFeatured())
            .isActive(category.getIsActive())
            .sortOrder(category.getSortOrder())
            .parentId(category.getParent() != null ? category.getParent().getId() : null)
            .productCount(totalCount)
            .build();
    }

    private CategoryResponse mapToResponseWithChildren(Category category) {
        CategoryResponse response = mapToResponse(category);
        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            List<CategoryResponse> childResponses = category.getChildren().stream()
                .filter(c -> !c.getIsDeleted())
                .map(this::mapToResponseWithChildren)
                .collect(Collectors.toList());
            response.setChildren(childResponses);
        }
        return response;
    }
}
