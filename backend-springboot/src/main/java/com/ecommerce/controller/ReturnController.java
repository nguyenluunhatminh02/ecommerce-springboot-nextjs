package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateReturnRequestRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ReturnRequestResponse;
import com.ecommerce.service.ReturnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/returns")
@RequiredArgsConstructor
@Tag(name = "Returns", description = "APIs for return/refund management")
public class ReturnController {

    private final ReturnService returnService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a return request")
    public ResponseEntity<ApiResponse<ReturnRequestResponse>> createReturn(
            @Valid @RequestBody CreateReturnRequestRequest request,
            @RequestParam UUID userId) {
        ReturnRequestResponse returnRequest = returnService.createReturnRequest(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Return request submitted", returnRequest));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Approve a return request")
    public ResponseEntity<ApiResponse<ReturnRequestResponse>> approve(
            @PathVariable Long id,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(ApiResponse.success("Return request approved",
                returnService.approveReturnRequest(id, notes)));
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Reject a return request")
    public ResponseEntity<ApiResponse<ReturnRequestResponse>> reject(
            @PathVariable Long id,
            @RequestParam String reason) {
        return ResponseEntity.ok(ApiResponse.success("Return request rejected",
                returnService.rejectReturnRequest(id, reason)));
    }

    @PatchMapping("/{id}/ship")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Mark return as shipped by customer")
    public ResponseEntity<ApiResponse<ReturnRequestResponse>> markShipped(
            @PathVariable Long id,
            @RequestParam String trackingNumber) {
        return ResponseEntity.ok(ApiResponse.success("Return marked as shipped",
                returnService.markAsShipped(id, trackingNumber)));
    }

    @PatchMapping("/{id}/receive")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Mark return as received")
    public ResponseEntity<ApiResponse<ReturnRequestResponse>> markReceived(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Return received",
                returnService.markAsReceived(id)));
    }

    @PatchMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Process refund for return")
    public ResponseEntity<ApiResponse<ReturnRequestResponse>> processRefund(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Refund processed",
                returnService.processRefund(id)));
    }

    @PatchMapping("/{id}/close")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Close a return request")
    public ResponseEntity<ApiResponse<Void>> closeReturn(@PathVariable Long id) {
        returnService.closeReturnRequest(id);
        return ResponseEntity.ok(ApiResponse.success("Return closed"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get return request by ID")
    public ResponseEntity<ApiResponse<ReturnRequestResponse>> getReturn(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(returnService.getReturnRequest(id)));
    }

    @GetMapping("/number/{returnNumber}")
    @Operation(summary = "Get return by return number")
    public ResponseEntity<ApiResponse<ReturnRequestResponse>> getReturnByNumber(@PathVariable String returnNumber) {
        return ResponseEntity.ok(ApiResponse.success(returnService.getReturnRequestByNumber(returnNumber)));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user's return requests")
    public ResponseEntity<PageResponse<ReturnRequestResponse>> getUserReturns(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(returnService.getUserReturns(userId, page, size));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all return requests with filtering")
    public ResponseEntity<PageResponse<ReturnRequestResponse>> getAllReturns(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(returnService.getReturnRequests(status, page, size));
    }
}
