package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateAffiliateProgramRequest;
import com.ecommerce.dto.response.*;
import com.ecommerce.entity.AffiliateProgram;
import com.ecommerce.service.AffiliateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/affiliates")
@RequiredArgsConstructor
@Tag(name = "Affiliate Program", description = "APIs for affiliate program management")
public class AffiliateController {

    private final AffiliateService affiliateService;
    private final EntityManager entityManager;

    // ==================== PROGRAM CRUD (direct EntityManager) ====================

    @PostMapping("/programs")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Operation(summary = "Create an affiliate program")
    public ResponseEntity<ApiResponse<AffiliateProgramResponse>> createProgram(
            @Valid @RequestBody CreateAffiliateProgramRequest request) {
        AffiliateProgram program = new AffiliateProgram();
        program.setName(request.getName());
        program.setDescription(request.getDescription());
        program.setDefaultCommissionRate(request.getDefaultCommissionRate());
        if (request.getCommissionType() != null) {
            program.setCommissionType(AffiliateProgram.CommissionType.valueOf(request.getCommissionType()));
        }
        program.setCookieDurationDays(request.getCookieDurationDays());
        program.setMinimumPayoutAmount(request.getMinimumPayoutAmount());
        program.setPayoutFrequency(request.getPaymentFrequency());
        program.setAutoApprove(request.getAutoApprove() != null ? request.getAutoApprove() : false);
        program.setRequiresApproval(request.getRequireApproval() != null ? request.getRequireApproval() : true);
        program.setTermsAndConditions(request.getTermsAndConditions());
        program.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);

        entityManager.persist(program);
        entityManager.flush();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<AffiliateProgramResponse>builder()
                        .success(true)
                        .message("Affiliate program created")
                        .data(mapProgramToResponse(program))
                        .build());
    }

    @PutMapping("/programs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Operation(summary = "Update an affiliate program")
    public ResponseEntity<ApiResponse<AffiliateProgramResponse>> updateProgram(
            @PathVariable Long id,
            @Valid @RequestBody CreateAffiliateProgramRequest request) {
        AffiliateProgram program = entityManager.find(AffiliateProgram.class, id);
        if (program == null) throw new RuntimeException("Program not found");

        program.setName(request.getName());
        program.setDescription(request.getDescription());
        program.setDefaultCommissionRate(request.getDefaultCommissionRate());
        if (request.getCommissionType() != null) {
            program.setCommissionType(AffiliateProgram.CommissionType.valueOf(request.getCommissionType()));
        }
        program.setCookieDurationDays(request.getCookieDurationDays());
        program.setMinimumPayoutAmount(request.getMinimumPayoutAmount());
        program.setPayoutFrequency(request.getPaymentFrequency());
        if (request.getAutoApprove() != null) program.setAutoApprove(request.getAutoApprove());
        if (request.getRequireApproval() != null) program.setRequiresApproval(request.getRequireApproval());
        if (request.getTermsAndConditions() != null) program.setTermsAndConditions(request.getTermsAndConditions());
        if (request.getIsActive() != null) program.setIsActive(request.getIsActive());

        entityManager.merge(program);

        return ResponseEntity.ok(ApiResponse.<AffiliateProgramResponse>builder()
                .success(true)
                .data(mapProgramToResponse(program))
                .build());
    }

    @GetMapping("/programs/{id}")
    @Operation(summary = "Get affiliate program by ID")
    public ResponseEntity<ApiResponse<AffiliateProgramResponse>> getProgram(@PathVariable Long id) {
        AffiliateProgram program = entityManager.find(AffiliateProgram.class, id);
        if (program == null) throw new RuntimeException("Program not found");
        return ResponseEntity.ok(ApiResponse.<AffiliateProgramResponse>builder()
                .success(true)
                .data(mapProgramToResponse(program))
                .build());
    }

    @SuppressWarnings("unchecked")
    @GetMapping("/programs")
    @Operation(summary = "Get all affiliate programs")
    public ResponseEntity<ApiResponse<List<AffiliateProgramResponse>>> getAllPrograms() {
        List<AffiliateProgram> programs = entityManager
                .createQuery("SELECT p FROM AffiliateProgram p WHERE p.isActive = true ORDER BY p.createdAt DESC")
                .getResultList();
        List<AffiliateProgramResponse> responses = programs.stream()
                .map(this::mapProgramToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<AffiliateProgramResponse>>builder()
                .success(true)
                .data(responses)
                .build());
    }

    // ==================== AFFILIATE MANAGEMENT ====================

    @PostMapping("/register")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Register as an affiliate")
    public ResponseEntity<ApiResponse<AffiliateResponse>> register(
            @RequestParam Long programId,
            @RequestParam UUID userId) {
        AffiliateResponse affiliate = affiliateService.registerAffiliate(userId, programId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<AffiliateResponse>builder()
                        .success(true)
                        .message("Affiliate registration submitted")
                        .data(affiliate)
                        .build());
    }

    @PatchMapping("/{affiliateId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve an affiliate")
    public ResponseEntity<ApiResponse<AffiliateResponse>> approve(@PathVariable Long affiliateId) {
        return ResponseEntity.ok(ApiResponse.<AffiliateResponse>builder()
                .success(true)
                .message("Affiliate approved")
                .data(affiliateService.approveAffiliate(affiliateId))
                .build());
    }

    @PatchMapping("/{affiliateId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reject an affiliate")
    public ResponseEntity<ApiResponse<AffiliateResponse>> reject(
            @PathVariable Long affiliateId,
            @RequestParam String reason) {
        return ResponseEntity.ok(ApiResponse.<AffiliateResponse>builder()
                .success(true)
                .message("Affiliate rejected")
                .data(affiliateService.rejectAffiliate(affiliateId, reason))
                .build());
    }

    @PatchMapping("/{affiliateId}/suspend")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Suspend an affiliate")
    public ResponseEntity<ApiResponse<Void>> suspend(
            @PathVariable Long affiliateId,
            @RequestParam String reason) {
        affiliateService.suspendAffiliate(affiliateId, reason);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Affiliate suspended")
                .build());
    }

    @PostMapping("/track-click")
    @Operation(summary = "Track affiliate link click")
    public ResponseEntity<ApiResponse<Void>> trackClick(@RequestParam String affiliateCode) {
        affiliateService.trackClick(affiliateCode);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .build());
    }

    @PostMapping("/track-conversion")
    @Operation(summary = "Track conversion and calculate commission")
    public ResponseEntity<ApiResponse<Void>> trackConversion(
            @RequestParam String affiliateCode,
            @RequestParam BigDecimal orderAmount) {
        affiliateService.trackConversion(affiliateCode, orderAmount);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Conversion tracked, commission calculated")
                .build());
    }

    @GetMapping("/{affiliateId}")
    @Operation(summary = "Get affiliate details")
    public ResponseEntity<ApiResponse<AffiliateResponse>> getAffiliate(@PathVariable Long affiliateId) {
        return ResponseEntity.ok(ApiResponse.<AffiliateResponse>builder()
                .success(true)
                .data(affiliateService.getAffiliate(affiliateId))
                .build());
    }

    @GetMapping("/code/{affiliateCode}")
    @Operation(summary = "Get affiliate by code")
    public ResponseEntity<ApiResponse<AffiliateResponse>> getAffiliateByCode(@PathVariable String affiliateCode) {
        return ResponseEntity.ok(ApiResponse.<AffiliateResponse>builder()
                .success(true)
                .data(affiliateService.getAffiliateByCode(affiliateCode))
                .build());
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user's affiliate")
    public ResponseEntity<ApiResponse<AffiliateResponse>> getMyAffiliate(@CurrentUser UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.<AffiliateResponse>builder()
                .success(true)
                .data(affiliateService.getUserAffiliate(principal.getId()))
                .build());
    }

    @GetMapping("/me/stats")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user's affiliate stats")
    public ResponseEntity<ApiResponse<AffiliateResponse>> getMyAffiliateStats(@CurrentUser UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.<AffiliateResponse>builder()
                .success(true)
                .data(affiliateService.getUserAffiliate(principal.getId()))
                .build());
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get affiliate by user ID")
    public ResponseEntity<ApiResponse<AffiliateResponse>> getAffiliateByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.<AffiliateResponse>builder()
                .success(true)
                .data(affiliateService.getUserAffiliate(userId))
                .build());
    }

    @GetMapping("/program/{programId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get affiliates by program with pagination")
    public ResponseEntity<PageResponse<AffiliateResponse>> getAffiliatesByProgram(
            @PathVariable Long programId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(affiliateService.getAffiliates(programId, page, size));
    }

    @GetMapping("/top")
    @Operation(summary = "Get top performing affiliates")
    public ResponseEntity<PageResponse<AffiliateResponse>> getTopAffiliates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(affiliateService.getTopAffiliates(page, size));
    }

    @PostMapping("/{affiliateId}/payout")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Request affiliate payout")
    public ResponseEntity<ApiResponse<Void>> requestPayout(
            @PathVariable Long affiliateId,
            @RequestParam BigDecimal amount) {
        affiliateService.requestPayout(affiliateId, amount);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Payout requested")
                .build());
    }

    private AffiliateProgramResponse mapProgramToResponse(AffiliateProgram program) {
        AffiliateProgramResponse.AffiliateProgramResponseBuilder builder = AffiliateProgramResponse.builder()
                .id(program.getId())
                .name(program.getName())
                .description(program.getDescription())
                .defaultCommissionRate(program.getDefaultCommissionRate())
                .commissionType(program.getCommissionType() != null ? program.getCommissionType().name() : null)
                .cookieDurationDays(program.getCookieDurationDays())
                .minimumPayoutAmount(program.getMinimumPayoutAmount())
                .paymentFrequency(program.getPayoutFrequency())
                .autoApprove(program.getAutoApprove())
                .requireApproval(program.getRequiresApproval())
                .termsAndConditions(program.getTermsAndConditions())
                .isActive(program.getIsActive())
                .createdAt(program.getCreatedAt())
                .updatedAt(program.getUpdatedAt());

        if (program.getAffiliates() != null) {
            builder.totalAffiliates(program.getAffiliates().size());
        }

        if (program.getTiers() != null) {
            List<AffiliateProgramResponse.AffiliateTierResponse> tierResponses = program.getTiers().stream()
                    .map(tier -> AffiliateProgramResponse.AffiliateTierResponse.builder()
                            .id(tier.getId())
                            .name(tier.getName())
                            .commissionRate(tier.getCommissionRate())
                            .minimumSalesAmount(tier.getMinimumSalesAmount())
                            .build())
                    .collect(Collectors.toList());
            builder.tiers(tierResponses);
        }

        return builder.build();
    }
}
