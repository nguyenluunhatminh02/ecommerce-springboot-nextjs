package com.ecommerce.controller;

import com.ecommerce.dto.request.WalletOperationRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.WalletResponse;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @GetMapping
    public ResponseEntity<ApiResponse<WalletResponse>> getWallet(@CurrentUser UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(walletService.getWallet(principal.getId())));
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<WalletResponse>> deposit(
            @CurrentUser UserPrincipal principal,
            @Valid @RequestBody WalletOperationRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Deposit successful",
                walletService.deposit(principal.getId(), request)));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<WalletResponse>> withdraw(
            @CurrentUser UserPrincipal principal,
            @Valid @RequestBody WalletOperationRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Withdrawal successful",
                walletService.withdraw(principal.getId(), request)));
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<Page<WalletResponse.WalletTransactionResponse>>> getTransactions(
            @CurrentUser UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                walletService.getTransactions(principal.getId(), PageRequest.of(page, size))));
    }
}
