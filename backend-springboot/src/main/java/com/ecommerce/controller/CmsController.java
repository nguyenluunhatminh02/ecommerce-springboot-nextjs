package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.entity.CmsPage;
import com.ecommerce.repository.CmsPageRepository;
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

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/cms")
@RequiredArgsConstructor
@Tag(name = "CMS", description = "APIs for content management system")
public class CmsController {

    private final CmsPageRepository cmsPageRepository;

    @PostMapping("/pages")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a CMS page")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createPage(
            @RequestBody Map<String, Object> request) {
        CmsPage page = new CmsPage();
        page.setTitle((String) request.get("title"));
        page.setSlug((String) request.get("slug"));
        page.setContent((String) request.get("content"));
        page.setMetaTitle((String) request.get("metaTitle"));
        page.setMetaDescription((String) request.get("metaDescription"));
        page.setMetaKeywords((String) request.get("metaKeywords"));
        page.setTemplate((String) request.getOrDefault("template", "default"));

        // Status is PageStatus enum
        String statusStr = (String) request.getOrDefault("status", "DRAFT");
        try {
            page.setStatus(CmsPage.PageStatus.valueOf(statusStr.toUpperCase()));
        } catch (IllegalArgumentException e) {
            page.setStatus(CmsPage.PageStatus.DRAFT);
        }

        page.setSortOrder(request.get("sortOrder") != null ? ((Number) request.get("sortOrder")).intValue() : 0);

        Boolean publish = (Boolean) request.get("publish");
        if (Boolean.TRUE.equals(publish)) {
            page.setStatus(CmsPage.PageStatus.PUBLISHED);
            page.setPublishedAt(LocalDateTime.now());
        }

        CmsPage saved = cmsPageRepository.save(page);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<Map<String, Object>>builder()
                        .success(true)
                        .message("CMS page created")
                        .data(mapToResponse(saved))
                        .build());
    }

    @PutMapping("/pages/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a CMS page")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updatePage(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        CmsPage page = cmsPageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("CMS page not found"));
        if (request.get("title") != null) page.setTitle((String) request.get("title"));
        if (request.get("slug") != null) page.setSlug((String) request.get("slug"));
        if (request.get("content") != null) page.setContent((String) request.get("content"));
        if (request.get("metaTitle") != null) page.setMetaTitle((String) request.get("metaTitle"));
        if (request.get("metaDescription") != null) page.setMetaDescription((String) request.get("metaDescription"));
        if (request.get("metaKeywords") != null) page.setMetaKeywords((String) request.get("metaKeywords"));
        if (request.get("template") != null) page.setTemplate((String) request.get("template"));
        if (request.get("status") != null) {
            try {
                page.setStatus(CmsPage.PageStatus.valueOf(request.get("status").toString().toUpperCase()));
            } catch (IllegalArgumentException e) { /* ignore */ }
        }
        if (request.get("sortOrder") != null) page.setSortOrder(((Number) request.get("sortOrder")).intValue());

        CmsPage saved = cmsPageRepository.save(page);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("CMS page updated")
                .data(mapToResponse(saved))
                .build());
    }

    @GetMapping("/pages/{id}")
    @Operation(summary = "Get CMS page by ID")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPage(@PathVariable Long id) {
        CmsPage page = cmsPageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("CMS page not found"));
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(mapToResponse(page))
                .build());
    }

    @GetMapping("/pages/slug/{slug}")
    @Operation(summary = "Get CMS page by slug")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPageBySlug(@PathVariable String slug) {
        CmsPage page = cmsPageRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("CMS page not found"));
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .data(mapToResponse(page))
                .build());
    }

    @GetMapping("/pages")
    @Operation(summary = "Get all CMS pages with pagination")
    public ResponseEntity<PageResponse<Map<String, Object>>> getAllPages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        Page<CmsPage> pages;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("sortOrder").ascending());
        if (status != null && !status.isEmpty()) {
            try {
                CmsPage.PageStatus pageStatus = CmsPage.PageStatus.valueOf(status.toUpperCase());
                pages = cmsPageRepository.findByStatus(pageStatus, pageRequest);
            } catch (IllegalArgumentException e) {
                pages = cmsPageRepository.findAll(pageRequest);
            }
        } else {
            pages = cmsPageRepository.findAll(pageRequest);
        }

        List<Map<String, Object>> content = pages.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(PageResponse.<Map<String, Object>>builder()
                .content(content)
                .page(pages.getNumber())
                .size(pages.getSize())
                .totalElements(pages.getTotalElements())
                .totalPages(pages.getTotalPages())
                .last(pages.isLast())
                .build());
    }

    @GetMapping("/pages/navigation")
    @Operation(summary = "Get navigation pages")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getNavigationPages() {
        List<Map<String, Object>> pages = cmsPageRepository
                .findByStatusAndShowInNavigationTrue(CmsPage.PageStatus.PUBLISHED)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder()
                .success(true)
                .data(pages)
                .build());
    }

    @GetMapping("/pages/footer")
    @Operation(summary = "Get footer pages")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getFooterPages() {
        List<Map<String, Object>> pages = cmsPageRepository
                .findByStatusAndShowInFooterTrue(CmsPage.PageStatus.PUBLISHED)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder()
                .success(true)
                .data(pages)
                .build());
    }

    @PatchMapping("/pages/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Publish a CMS page")
    public ResponseEntity<ApiResponse<Map<String, Object>>> publishPage(@PathVariable Long id) {
        CmsPage page = cmsPageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("CMS page not found"));
        page.setStatus(CmsPage.PageStatus.PUBLISHED);
        page.setPublishedAt(LocalDateTime.now());
        CmsPage saved = cmsPageRepository.save(page);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Page published")
                .data(mapToResponse(saved))
                .build());
    }

    @PatchMapping("/pages/{id}/unpublish")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Unpublish a CMS page")
    public ResponseEntity<ApiResponse<Map<String, Object>>> unpublishPage(@PathVariable Long id) {
        CmsPage page = cmsPageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("CMS page not found"));
        page.setStatus(CmsPage.PageStatus.DRAFT);
        CmsPage saved = cmsPageRepository.save(page);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Page unpublished")
                .data(mapToResponse(saved))
                .build());
    }

    @DeleteMapping("/pages/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a CMS page")
    public ResponseEntity<ApiResponse<Void>> deletePage(@PathVariable Long id) {
        cmsPageRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Page deleted")
                .build());
    }

    private Map<String, Object> mapToResponse(CmsPage page) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", page.getId());
        map.put("title", page.getTitle());
        map.put("slug", page.getSlug());
        map.put("excerpt", page.getExcerpt());
        map.put("content", page.getContent());
        map.put("featuredImage", page.getFeaturedImage());
        map.put("status", page.getStatus() != null ? page.getStatus().name() : null);
        map.put("pageType", page.getPageType() != null ? page.getPageType().name() : null);
        map.put("template", page.getTemplate());
        map.put("showInNavigation", page.getShowInNavigation());
        map.put("showInFooter", page.getShowInFooter());
        map.put("sortOrder", page.getSortOrder());
        map.put("metaTitle", page.getMetaTitle());
        map.put("metaDescription", page.getMetaDescription());
        map.put("metaKeywords", page.getMetaKeywords());
        map.put("viewCount", page.getViewCount());
        map.put("publishedAt", page.getPublishedAt());
        map.put("createdAt", page.getCreatedAt());
        map.put("updatedAt", page.getUpdatedAt());
        return map;
    }
}
