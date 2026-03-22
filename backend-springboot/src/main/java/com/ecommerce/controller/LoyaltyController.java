package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateLoyaltyProgramRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.LoyaltyMemberResponse;
import com.ecommerce.dto.response.LoyaltyProgramResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.service.LoyaltyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loyalty")
@RequiredArgsConstructor
@Tag(name = "Loyalty Program", description = "APIs for loyalty and rewards management")
public class LoyaltyController {

    private final LoyaltyService loyaltyService;

    @PostMapping("/programs")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a loyalty program")
    public ResponseEntity<ApiResponse<LoyaltyProgramResponse>> createProgram(
            @Valid @RequestBody CreateLoyaltyProgramRequest request) {
        LoyaltyProgramResponse program = loyaltyService.createProgram(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Loyalty program created", program));
    }

    @PutMapping("/programs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a loyalty program")
    public ResponseEntity<ApiResponse<LoyaltyProgramResponse>> updateProgram(
            @PathVariable Long id,
            @Valid @RequestBody CreateLoyaltyProgramRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Loyalty program updated", loyaltyService.updateProgram(id, request)));
    }

    @GetMapping("/programs/{id}")
    @Operation(summary = "Get loyalty program by ID")
    public ResponseEntity<ApiResponse<LoyaltyProgramResponse>> getProgram(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Success", loyaltyService.getProgram(id)));
    }

    @GetMapping("/programs")
    @Operation(summary = "Get all loyalty programs")
    public ResponseEntity<ApiResponse<List<LoyaltyProgramResponse>>> getAllPrograms() {
        return ResponseEntity.ok(ApiResponse.success("Success", loyaltyService.getAllPrograms()));
    }

    @PostMapping("/programs/{programId}/enroll")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Enroll user in loyalty program")
    public ResponseEntity<ApiResponse<LoyaltyMemberResponse>> enroll(
            @PathVariable Long programId,
            @RequestParam UUID userId) {
        LoyaltyMemberResponse member = loyaltyService.enrollMember(programId, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Enrolled in loyalty program", member));
    }

    @PostMapping("/members/{memberId}/earn")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SYSTEM')")
    @Operation(summary = "Add points to member account")
    public ResponseEntity<ApiResponse<LoyaltyMemberResponse>> earnPoints(
            @PathVariable Long memberId,
            @RequestParam Integer points,
            @RequestParam String description,
            @RequestParam(required = false) UUID orderId) {
        return ResponseEntity.ok(ApiResponse.success(points + " points earned",
                loyaltyService.earnPoints(memberId, points, description, orderId)));
    }

    @PostMapping("/members/{memberId}/redeem")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Redeem points")
    public ResponseEntity<ApiResponse<LoyaltyMemberResponse>> redeemPoints(
            @PathVariable Long memberId,
            @RequestParam Integer points,
            @RequestParam String description) {
        return ResponseEntity.ok(ApiResponse.success(points + " points redeemed",
                loyaltyService.redeemPoints(memberId, points, description)));
    }

    @GetMapping("/members/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user's loyalty membership")
    public ResponseEntity<ApiResponse<LoyaltyMemberResponse>> getMyMembership(@CurrentUser UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success("Success", loyaltyService.getMemberByUserId(principal.getId())));
    }

    @GetMapping("/members/me/points-history")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user's points history")
    public ResponseEntity<ApiResponse<LoyaltyMemberResponse>> getMyPointsHistory(@CurrentUser UserPrincipal principal) {
        LoyaltyMemberResponse member = loyaltyService.getMemberByUserId(principal.getId());
        if (member != null && member.getId() != null) {
            return ResponseEntity.ok(ApiResponse.success("Success", loyaltyService.getMemberWithTransactions(member.getId())));
        }
        return ResponseEntity.ok(ApiResponse.success("Success", member));
    }

    @PostMapping("/members/me/redeem")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Redeem points for current user")
    public ResponseEntity<ApiResponse<LoyaltyMemberResponse>> redeemMyPoints(
            @CurrentUser UserPrincipal principal,
            @RequestBody java.util.Map<String, Object> body) {
        LoyaltyMemberResponse member = loyaltyService.getMemberByUserId(principal.getId());
        Integer points = (Integer) body.get("points");
        return ResponseEntity.ok(ApiResponse.success(points + " points redeemed",
                loyaltyService.redeemPoints(member.getId(), points, "User redemption")));
    }

    @GetMapping("/members/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get member info by user ID")
    public ResponseEntity<ApiResponse<LoyaltyMemberResponse>> getMemberByUser(
            @PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.success("Success", loyaltyService.getMemberByUserId(userId)));
    }

    @GetMapping("/members")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all loyalty members with pagination")
    public ResponseEntity<PageResponse<LoyaltyMemberResponse>> getAllMembers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(loyaltyService.getAllMembers(page, size));
    }

    @GetMapping("/members/{memberId}/points-history")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get points transaction history")
    public ResponseEntity<ApiResponse<LoyaltyMemberResponse>> getPointsHistory(
            @PathVariable Long memberId) {
        return ResponseEntity.ok(ApiResponse.success("Success", loyaltyService.getMemberWithTransactions(memberId)));
    }

    @PostMapping("/referral")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Process a referral")
    public ResponseEntity<ApiResponse<Void>> processReferral(
            @RequestParam Long referrerId,
            @RequestParam Long referredId,
            @RequestParam Long programId) {
        loyaltyService.processReferral(referrerId, referredId, programId);
        return ResponseEntity.ok(ApiResponse.success("Referral processed, points awarded", null));
    }

    @PostMapping("/members/{memberId}/birthday-bonus")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SYSTEM')")
    @Operation(summary = "Grant birthday bonus points")
    public ResponseEntity<ApiResponse<Void>> grantBirthdayBonus(
            @PathVariable Long memberId) {
        loyaltyService.grantBirthdayBonus(memberId);
        return ResponseEntity.ok(ApiResponse.success("Birthday bonus granted", null));
    }

    @PostMapping("/members/{memberId}/check-tier")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SYSTEM')")
    @Operation(summary = "Check and update member tier")
    public ResponseEntity<ApiResponse<LoyaltyMemberResponse>> checkTierUpgrade(
            @PathVariable Long memberId) {
        return ResponseEntity.ok(ApiResponse.success("Tier check complete", loyaltyService.checkTierUpgrade(memberId)));
    }

    @GetMapping("/programs/{programId}/calculate-points")
    @Operation(summary = "Calculate points for an order amount")
    public ResponseEntity<ApiResponse<Integer>> calculatePoints(
            @PathVariable Long programId,
            @RequestParam BigDecimal orderAmount) {
        return ResponseEntity.ok(ApiResponse.success("Success", loyaltyService.calculatePointsForOrder(programId, orderAmount)));
    }
}
