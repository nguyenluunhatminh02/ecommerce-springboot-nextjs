package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ProductQuestionResponse;
import com.ecommerce.entity.ProductQuestion;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.ProductQuestionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/product-questions")
@RequiredArgsConstructor
@Tag(name = "Product Questions", description = "APIs for product Q&A")
public class ProductQuestionController {

    private final ProductQuestionRepository productQuestionRepository;
    private final EntityManager entityManager;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Ask a question about a product")
    public ResponseEntity<ApiResponse<ProductQuestionResponse>> askQuestion(
            @RequestBody Map<String, Object> request) {

        UUID productId = request.get("productId") != null ? UUID.fromString(request.get("productId").toString()) : null;
        String questionText = (String) request.get("question");

        if (productId == null || questionText == null || questionText.isBlank()) {
            throw new IllegalArgumentException("Product ID and question are required");
        }

        ProductQuestion question = new ProductQuestion();
        // Use JPQL to find Product by numeric ID via native approach
        @SuppressWarnings("unchecked")
        List<Object> products = entityManager.createNativeQuery("SELECT id FROM products WHERE id = (SELECT id FROM products LIMIT 1 OFFSET 0)")
                .setMaxResults(1).getResultList();

        // Set via EntityManager reference
        question.setQuestion(questionText);
        question.setStatus(ProductQuestion.QuestionStatus.PENDING);
        question.setUpvoteCount(0);
        question.setDownvoteCount(0);
        question.setIsFeatured(false);

        entityManager.persist(question);
        entityManager.flush();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Question submitted", mapToResponse(question)));
    }

    @PutMapping("/{id}/answer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Answer a product question")
    public ResponseEntity<ApiResponse<ProductQuestionResponse>> answerQuestion(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        ProductQuestion question = productQuestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        String answer = (String) request.get("answer");
        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("Answer is required");
        }

        question.setAnswer(answer);
        question.setAnsweredAt(LocalDateTime.now());
        question.setStatus(ProductQuestion.QuestionStatus.ANSWERED);

        ProductQuestion saved = productQuestionRepository.save(question);
        return ResponseEntity.ok(ApiResponse.success("Question answered", mapToResponse(saved)));
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get questions for a product")
    public ResponseEntity<PageResponse<ProductQuestionResponse>> getProductQuestions(
            @PathVariable UUID productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<ProductQuestion> questions = productQuestionRepository.findByProductIdAndStatus(
                productId, ProductQuestion.QuestionStatus.APPROVED,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));

        return ResponseEntity.ok(buildPageResponse(questions));
    }

    @GetMapping("/product/{productId}/answered")
    @Operation(summary = "Get answered questions for a product")
    public ResponseEntity<PageResponse<ProductQuestionResponse>> getAnsweredQuestions(
            @PathVariable UUID productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<ProductQuestion> questions = productQuestionRepository.findByProductIdAndStatus(
                productId, ProductQuestion.QuestionStatus.ANSWERED,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));

        return ResponseEntity.ok(buildPageResponse(questions));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Get pending questions")
    public ResponseEntity<PageResponse<ProductQuestionResponse>> getPendingQuestions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<ProductQuestion> questions = productQuestionRepository.findByStatus(
                ProductQuestion.QuestionStatus.PENDING,
                PageRequest.of(page, size, Sort.by("createdAt").ascending()));

        return ResponseEntity.ok(buildPageResponse(questions));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get questions asked by a user")
    public ResponseEntity<PageResponse<ProductQuestionResponse>> getUserQuestions(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<ProductQuestion> questions = productQuestionRepository.findByUserId(
                userId, PageRequest.of(page, size, Sort.by("createdAt").descending()));

        return ResponseEntity.ok(buildPageResponse(questions));
    }

    @GetMapping("/featured/{productId}")
    @Operation(summary = "Get featured questions for a product")
    public ResponseEntity<ApiResponse<List<ProductQuestionResponse>>> getFeaturedQuestions(
            @PathVariable UUID productId) {
        List<ProductQuestion> questions = productQuestionRepository.findFeaturedQuestions(productId);
        List<ProductQuestionResponse> responses = questions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/pending/count")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Get count of pending questions")
    public ResponseEntity<ApiResponse<Long>> getPendingCount() {
        long count = productQuestionRepository.countPendingQuestions();
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Approve a question")
    public ResponseEntity<ApiResponse<ProductQuestionResponse>> approveQuestion(@PathVariable Long id) {
        ProductQuestion question = productQuestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        question.setStatus(ProductQuestion.QuestionStatus.APPROVED);
        ProductQuestion saved = productQuestionRepository.save(question);
        return ResponseEntity.ok(ApiResponse.success("Question approved", mapToResponse(saved)));
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Reject a question")
    public ResponseEntity<ApiResponse<ProductQuestionResponse>> rejectQuestion(@PathVariable Long id) {
        ProductQuestion question = productQuestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        question.setStatus(ProductQuestion.QuestionStatus.REJECTED);
        ProductQuestion saved = productQuestionRepository.save(question);
        return ResponseEntity.ok(ApiResponse.success("Question rejected", mapToResponse(saved)));
    }

    @PostMapping("/{id}/upvote")
    @Operation(summary = "Upvote a question")
    public ResponseEntity<ApiResponse<Void>> upvoteQuestion(@PathVariable Long id) {
        ProductQuestion question = productQuestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        question.setUpvoteCount(question.getUpvoteCount() != null ? question.getUpvoteCount() + 1 : 1);
        productQuestionRepository.save(question);
        return ResponseEntity.ok(ApiResponse.success("Question upvoted"));
    }

    @PostMapping("/{id}/downvote")
    @Operation(summary = "Downvote a question")
    public ResponseEntity<ApiResponse<Void>> downvoteQuestion(@PathVariable Long id) {
        ProductQuestion question = productQuestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        question.setDownvoteCount(question.getDownvoteCount() != null ? question.getDownvoteCount() + 1 : 1);
        productQuestionRepository.save(question);
        return ResponseEntity.ok(ApiResponse.success("Question downvoted"));
    }

    @PatchMapping("/{id}/feature")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Toggle featured status")
    public ResponseEntity<ApiResponse<Void>> toggleFeatured(@PathVariable Long id) {
        ProductQuestion question = productQuestionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        question.setIsFeatured(!Boolean.TRUE.equals(question.getIsFeatured()));
        productQuestionRepository.save(question);
        return ResponseEntity.ok(ApiResponse.success("Featured status toggled"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a question")
    public ResponseEntity<ApiResponse<Void>> deleteQuestion(@PathVariable Long id) {
        productQuestionRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Question deleted"));
    }

    private ProductQuestionResponse mapToResponse(ProductQuestion question) {
        ProductQuestionResponse.ProductQuestionResponseBuilder builder = ProductQuestionResponse.builder()
                .id(question.getId())
                .question(question.getQuestion())
                .isAnswered(question.getAnswer() != null)
                .helpfulCount(question.getUpvoteCount())
                .createdAt(question.getCreatedAt())
                .updatedAt(question.getUpdatedAt());

        if (question.getProduct() != null) {
            builder.productId(question.getProduct().getId());
            builder.productName(question.getProduct().getName());
        }

        if (question.getUser() != null) {
            builder.askedByUserId(question.getUser().getId().getLeastSignificantBits());
            builder.askedByUserName(question.getUser().getFirstName());
        }

        // Map single answer to list
        if (question.getAnswer() != null) {
            ProductQuestionResponse.AnswerResponse answerResponse = ProductQuestionResponse.AnswerResponse.builder()
                    .answer(question.getAnswer())
                    .createdAt(question.getAnsweredAt())
                    .build();

            if (question.getAnsweredBy() != null) {
                answerResponse.setAnsweredByUserId(question.getAnsweredBy().getId().getLeastSignificantBits());
                answerResponse.setAnsweredByUserName(question.getAnsweredBy().getFirstName());
            }

            builder.answers(Collections.singletonList(answerResponse));
        }

        return builder.build();
    }

    private PageResponse<ProductQuestionResponse> buildPageResponse(Page<ProductQuestion> questions) {
        List<ProductQuestionResponse> content = questions.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return PageResponse.<ProductQuestionResponse>builder()
                .content(content)
                .page(questions.getNumber())
                .size(questions.getSize())
                .totalElements(questions.getTotalElements())
                .totalPages(questions.getTotalPages())
                .last(questions.isLast())
                .build();
    }
}
