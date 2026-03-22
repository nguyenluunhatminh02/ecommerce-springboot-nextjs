package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.entity.Collection;
import com.ecommerce.repository.CollectionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/collections")
@RequiredArgsConstructor
@Tag(name = "Collections", description = "APIs for product collection management")
public class CollectionController {

    private final CollectionRepository collectionRepository;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a collection")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createCollection(
            @RequestBody Map<String, Object> request) {
        Collection collection = new Collection();
        collection.setName((String) request.get("name"));
        collection.setSlug((String) request.get("slug"));
        collection.setDescription((String) request.get("description"));
        collection.setImageUrl((String) request.get("imageUrl"));
        if (request.get("type") != null) {
            try {
                collection.setType(Collection.CollectionType.valueOf(request.get("type").toString()));
            } catch (IllegalArgumentException e) {
                collection.setType(Collection.CollectionType.MANUAL);
            }
        }
        collection.setIsActive(true);
        collection.setIsFeatured(false);
        collection.setSortOrder(request.get("sortOrder") != null ? ((Number) request.get("sortOrder")).intValue() : 0);

        Collection saved = collectionRepository.save(collection);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<Map<String, Object>>builder()
                        .success(true)
                        .message("Collection created")
                        .data(mapToResponse(saved))
                        .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a collection")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateCollection(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        Collection collection = collectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Collection not found"));
        if (request.get("name") != null) collection.setName((String) request.get("name"));
        if (request.get("slug") != null) collection.setSlug((String) request.get("slug"));
        if (request.get("description") != null) collection.setDescription((String) request.get("description"));
        if (request.get("imageUrl") != null) collection.setImageUrl((String) request.get("imageUrl"));
        if (request.get("type") != null) {
            try {
                collection.setType(Collection.CollectionType.valueOf(request.get("type").toString()));
            } catch (IllegalArgumentException e) { /* ignore */ }
        }
        if (request.get("sortOrder") != null) collection.setSortOrder(((Number) request.get("sortOrder")).intValue());

        Collection saved = collectionRepository.save(collection);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Collection updated")
                .data(mapToResponse(saved))
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get collection by ID")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCollection(@PathVariable Long id) {
        Collection collection = collectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Collection not found"));
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(mapToResponse(collection))
                .build());
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Get collection by slug")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCollectionBySlug(@PathVariable String slug) {
        Collection collection = collectionRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Collection not found"));
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(mapToResponse(collection))
                .build());
    }

    @GetMapping
    @Operation(summary = "Get all collections with pagination")
    public ResponseEntity<PageResponse<Map<String, Object>>> getAllCollections(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Collection> collections = collectionRepository.findAll(
                PageRequest.of(page, size, Sort.by("sortOrder").ascending()));
        List<Map<String, Object>> content = collections.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(PageResponse.<Map<String, Object>>builder()
                .content(content)
                .page(collections.getNumber())
                .size(collections.getSize())
                .totalElements(collections.getTotalElements())
                .totalPages(collections.getTotalPages())
                .last(collections.isLast())
                .build());
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active collections")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getActiveCollections() {
        List<Map<String, Object>> collections = collectionRepository.findByIsActiveTrueOrderBySortOrderAsc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder()
                .success(true)
                .data(collections)
                .build());
    }

    @GetMapping("/featured")
    @Operation(summary = "Get featured collections")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getFeaturedCollections() {
        List<Map<String, Object>> collections = collectionRepository.findByIsFeaturedTrueAndIsActiveTrueOrderBySortOrderAsc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder()
                .success(true)
                .data(collections)
                .build());
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get collections by type")
    public ResponseEntity<PageResponse<Map<String, Object>>> getCollectionsByType(
            @PathVariable String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Collection.CollectionType collectionType;
        try {
            collectionType = Collection.CollectionType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            collectionType = Collection.CollectionType.MANUAL;
        }
        Page<Collection> collections = collectionRepository.findByType(collectionType,
                PageRequest.of(page, size, Sort.by("sortOrder").ascending()));
        List<Map<String, Object>> content = collections.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(PageResponse.<Map<String, Object>>builder()
                .content(content)
                .page(collections.getNumber())
                .size(collections.getSize())
                .totalElements(collections.getTotalElements())
                .totalPages(collections.getTotalPages())
                .last(collections.isLast())
                .build());
    }

    @PatchMapping("/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Toggle collection active status")
    public ResponseEntity<ApiResponse<Void>> toggleCollection(@PathVariable Long id) {
        Collection collection = collectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Collection not found"));
        collection.setIsActive(!collection.getIsActive());
        collectionRepository.save(collection);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Collection status toggled")
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a collection")
    public ResponseEntity<ApiResponse<Void>> deleteCollection(@PathVariable Long id) {
        collectionRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Collection deleted")
                .build());
    }

    private Map<String, Object> mapToResponse(Collection collection) {
        java.util.LinkedHashMap<String, Object> map = new java.util.LinkedHashMap<>();
        map.put("id", collection.getId());
        map.put("name", collection.getName());
        map.put("slug", collection.getSlug());
        map.put("description", collection.getDescription());
        map.put("imageUrl", collection.getImageUrl());
        map.put("bannerUrl", collection.getBannerUrl());
        map.put("type", collection.getType() != null ? collection.getType().name() : null);
        map.put("isActive", collection.getIsActive());
        map.put("isFeatured", collection.getIsFeatured());
        map.put("sortOrder", collection.getSortOrder());
        map.put("productCount", collection.getProducts() != null ? collection.getProducts().size() : 0);
        map.put("createdAt", collection.getCreatedAt());
        map.put("updatedAt", collection.getUpdatedAt());
        return map;
    }
}
