package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateAddressRequest;
import com.ecommerce.dto.response.AddressResponse;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> createAddress(
            @CurrentUser UserPrincipal principal,
            @Valid @RequestBody CreateAddressRequest request) {
        AddressResponse address = addressService.createAddress(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Address created", address));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @PathVariable UUID id,
            @CurrentUser UserPrincipal principal,
            @Valid @RequestBody CreateAddressRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
            addressService.updateAddress(id, principal.getId(), request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getMyAddresses(
            @CurrentUser UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(addressService.getUserAddresses(principal.getId())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> getAddress(
            @PathVariable UUID id,
            @CurrentUser UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(addressService.getAddressById(id, principal.getId())));
    }

    @GetMapping("/default")
    public ResponseEntity<ApiResponse<AddressResponse>> getDefaultAddress(
            @CurrentUser UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(addressService.getDefaultAddress(principal.getId())));
    }

    @PutMapping("/{id}/default")
    public ResponseEntity<ApiResponse<Void>> setDefaultAddress(
            @PathVariable UUID id,
            @CurrentUser UserPrincipal principal) {
        addressService.setDefaultAddress(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Default address set", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @PathVariable UUID id,
            @CurrentUser UserPrincipal principal) {
        addressService.deleteAddress(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Address deleted", null));
    }
}
