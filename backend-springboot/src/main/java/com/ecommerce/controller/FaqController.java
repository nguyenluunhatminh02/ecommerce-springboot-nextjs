package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateFaqRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.FaqResponse;
import com.ecommerce.entity.Faq;
import com.ecommerce.entity.FaqCategory;
import com.ecommerce.repository.FaqRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/faq")
@RequiredArgsConstructor
@Tag(name = "FAQ", description = "APIs for FAQ management")
public class FaqController {

    private final FaqRepository faqRepository;
    private final EntityManager entityManager;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a FAQ entry")
    public ResponseEntity<ApiResponse<FaqResponse>> createFaq(
            @Valid @RequestBody CreateFaqRequest request) {
        Faq faq = new Faq();
        faq.setQuestion(request.getQuestion());
        faq.setAnswer(request.getAnswer());
        if (request.getCategoryId() != null) {
            FaqCategory category = entityManager.find(FaqCategory.class, request.getCategoryId());
            faq.setCategory(category);
        }
        faq.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        faq.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        faq.setIsFeatured(request.getIsFeatured() != null ? request.getIsFeatured() : false);
        faq.setTags(request.getTags());
        faq.setHelpfulCount(0);
        faq.setNotHelpfulCount(0);
        faq.setViewCount(0L);

        Faq saved = faqRepository.save(faq);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<FaqResponse>builder()
                        .success(true)
                        .message("FAQ created")
                        .data(mapToFaqResponse(saved))
                        .build());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a FAQ entry")
    public ResponseEntity<ApiResponse<FaqResponse>> updateFaq(
            @PathVariable Long id,
            @Valid @RequestBody CreateFaqRequest request) {
        Faq faq = faqRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("FAQ not found"));
        faq.setQuestion(request.getQuestion());
        faq.setAnswer(request.getAnswer());
        if (request.getCategoryId() != null) {
            FaqCategory category = entityManager.find(FaqCategory.class, request.getCategoryId());
            faq.setCategory(category);
        }
        if (request.getSortOrder() != null) faq.setSortOrder(request.getSortOrder());
        if (request.getIsActive() != null) faq.setIsActive(request.getIsActive());
        if (request.getIsFeatured() != null) faq.setIsFeatured(request.getIsFeatured());
        if (request.getTags() != null) faq.setTags(request.getTags());

        Faq saved = faqRepository.save(faq);
        return ResponseEntity.ok(ApiResponse.<FaqResponse>builder()
                .success(true)
                .message("FAQ updated")
                .data(mapToFaqResponse(saved))
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get FAQ by ID")
    public ResponseEntity<ApiResponse<FaqResponse>> getFaq(@PathVariable Long id) {
        Faq faq = faqRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("FAQ not found"));
        return ResponseEntity.ok(ApiResponse.<FaqResponse>builder()
                .success(true)
                .data(mapToFaqResponse(faq))
                .build());
    }

    @GetMapping
    @Operation(summary = "Get all active FAQs")
    public ResponseEntity<ApiResponse<List<FaqResponse>>> getAllFaqs() {
        List<Faq> faqs = faqRepository.findByIsActiveTrueOrderBySortOrderAsc();
        List<FaqResponse> responses = faqs.stream()
                .map(this::mapToFaqResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<FaqResponse>>builder()
                .success(true)
                .data(responses)
                .build());
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get FAQs by category")
    public ResponseEntity<ApiResponse<Page<FaqResponse>>> getFaqsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Faq> faqs = faqRepository.findByCategoryIdAndIsActiveTrue(
                categoryId, PageRequest.of(page, size, Sort.by("sortOrder").ascending()));
        Page<FaqResponse> responses = faqs.map(this::mapToFaqResponse);
        return ResponseEntity.ok(ApiResponse.<Page<FaqResponse>>builder()
                .success(true)
                .data(responses)
                .build());
    }

    @GetMapping("/featured")
    @Operation(summary = "Get featured FAQs")
    public ResponseEntity<ApiResponse<List<FaqResponse>>> getFeaturedFaqs() {
        List<FaqResponse> faqs = faqRepository.findByIsFeaturedTrueAndIsActiveTrue()
                .stream()
                .map(this::mapToFaqResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<FaqResponse>>builder()
                .success(true)
                .data(faqs)
                .build());
    }

    @GetMapping("/search")
    @Operation(summary = "Search FAQs")
    public ResponseEntity<ApiResponse<Page<FaqResponse>>> searchFaqs(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Faq> faqs = faqRepository.search(query, PageRequest.of(page, size));
        Page<FaqResponse> responses = faqs.map(this::mapToFaqResponse);
        return ResponseEntity.ok(ApiResponse.<Page<FaqResponse>>builder()
                .success(true)
                .data(responses)
                .build());
    }

    @GetMapping("/popular")
    @Operation(summary = "Get most viewed FAQs")
    public ResponseEntity<ApiResponse<Page<FaqResponse>>> getPopularFaqs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Faq> faqs = faqRepository.findMostViewed(PageRequest.of(page, size));
        Page<FaqResponse> responses = faqs.map(this::mapToFaqResponse);
        return ResponseEntity.ok(ApiResponse.<Page<FaqResponse>>builder()
                .success(true)
                .data(responses)
                .build());
    }

    @PatchMapping("/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Toggle FAQ active status")
    public ResponseEntity<ApiResponse<Void>> toggleFaq(@PathVariable Long id) {
        Faq faq = faqRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("FAQ not found"));
        faq.setIsActive(!faq.getIsActive());
        faqRepository.save(faq);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("FAQ status toggled")
                .build());
    }

    @PostMapping("/{id}/helpful")
    @Operation(summary = "Mark FAQ as helpful")
    public ResponseEntity<ApiResponse<Void>> markHelpful(@PathVariable Long id) {
        Faq faq = faqRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("FAQ not found"));
        faq.setHelpfulCount(faq.getHelpfulCount() + 1);
        faqRepository.save(faq);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Marked as helpful")
                .build());
    }

    @PostMapping("/{id}/not-helpful")
    @Operation(summary = "Mark FAQ as not helpful")
    public ResponseEntity<ApiResponse<Void>> markNotHelpful(@PathVariable Long id) {
        Faq faq = faqRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("FAQ not found"));
        faq.setNotHelpfulCount(faq.getNotHelpfulCount() + 1);
        faqRepository.save(faq);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Marked as not helpful")
                .build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a FAQ")
    public ResponseEntity<ApiResponse<Void>> deleteFaq(@PathVariable Long id) {
        faqRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("FAQ deleted")
                .build());
    }

    private FaqResponse mapToFaqResponse(Faq faq) {
        FaqResponse.FaqResponseBuilder builder = FaqResponse.builder()
                .id(faq.getId())
                .question(faq.getQuestion())
                .answer(faq.getAnswer())
                .sortOrder(faq.getSortOrder())
                .isActive(faq.getIsActive())
                .isFeatured(faq.getIsFeatured())
                .tags(faq.getTags())
                .helpfulCount(faq.getHelpfulCount())
                .notHelpfulCount(faq.getNotHelpfulCount())
                .createdAt(faq.getCreatedAt())
                .updatedAt(faq.getUpdatedAt());

        if (faq.getViewCount() != null) {
            builder.viewCount(faq.getViewCount().intValue());
        }

        if (faq.getCategory() != null) {
            builder.categoryId(faq.getCategory().getId());
            builder.categoryName(faq.getCategory().getName());
        }

        return builder.build();
    }
}
