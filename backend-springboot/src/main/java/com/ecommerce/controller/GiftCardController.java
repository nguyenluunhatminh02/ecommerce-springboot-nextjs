package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateGiftCardRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.GiftCardResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.service.GiftCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@RequestMapping("/api/v1/gift-cards")
@RequiredArgsConstructor
@Tag(name = "Gift Cards", description = "APIs for gift card management")
public class GiftCardController {

    private final GiftCardService giftCardService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a new gift card")
    public ResponseEntity<ApiResponse<GiftCardResponse>> createGiftCard(
            @Valid @RequestBody CreateGiftCardRequest request,
            @RequestParam UUID userId) {
        GiftCardResponse giftCard = giftCardService.createGiftCard(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Gift card created successfully", giftCard));
    }

    @PostMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create gift cards in batch")
    public ResponseEntity<ApiResponse<List<GiftCardResponse>>> createBatchGiftCards(
            @RequestParam BigDecimal amount,
            @RequestParam int quantity,
            @RequestParam(required = false, defaultValue = "365") Integer validityDays) {
        List<GiftCardResponse> giftCards = giftCardService.batchCreateGiftCards(amount, quantity, validityDays);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(quantity + " gift cards created", giftCards));
    }

    @PostMapping("/{code}/redeem")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Redeem a gift card")
    public ResponseEntity<ApiResponse<GiftCardResponse>> redeemGiftCard(
            @PathVariable String code,
            @RequestParam UUID userId) {
        GiftCardResponse redeemed = giftCardService.redeemGiftCard(code, userId);
        return ResponseEntity.ok(ApiResponse.success("Gift card redeemed successfully", redeemed));
    }

    @PostMapping("/{code}/use")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Use gift card balance for purchase")
    public ResponseEntity<ApiResponse<BigDecimal>> useGiftCard(
            @PathVariable String code,
            @RequestParam BigDecimal amount,
            @RequestParam UUID orderId) {
        BigDecimal amountUsed = giftCardService.useGiftCard(code, amount, orderId);
        return ResponseEntity.ok(ApiResponse.success("Gift card applied", amountUsed));
    }

    @PostMapping("/{code}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Refund amount to gift card")
    public ResponseEntity<ApiResponse<Void>> refundGiftCard(
            @PathVariable String code,
            @RequestParam BigDecimal amount,
            @RequestParam UUID orderId) {
        giftCardService.refundToGiftCard(code, amount, orderId);
        return ResponseEntity.ok(ApiResponse.success("Refund applied to gift card"));
    }

    @GetMapping("/{code}/balance")
    @Operation(summary = "Check gift card balance")
    public ResponseEntity<ApiResponse<BigDecimal>> checkBalance(@PathVariable String code) {
        BigDecimal balance = giftCardService.checkBalance(code);
        return ResponseEntity.ok(ApiResponse.success(balance));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get all gift cards for a user")
    public ResponseEntity<ApiResponse<List<GiftCardResponse>>> getUserGiftCards(
            @PathVariable UUID userId) {
        List<GiftCardResponse> cards = giftCardService.getUserGiftCards(userId);
        return ResponseEntity.ok(ApiResponse.success(cards));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all gift cards with pagination")
    public ResponseEntity<PageResponse<GiftCardResponse>> getAllGiftCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(giftCardService.getAllGiftCards(page, size));
    }

    @GetMapping("/{code}")
    @Operation(summary = "Get gift card by code")
    public ResponseEntity<ApiResponse<GiftCardResponse>> getGiftCardByCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.success(giftCardService.getGiftCardByCode(code)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate a gift card")
    public ResponseEntity<ApiResponse<Void>> deactivateGiftCard(@PathVariable Long id) {
        giftCardService.deactivateGiftCard(id);
        return ResponseEntity.ok(ApiResponse.success("Gift card deactivated"));
    }
}
