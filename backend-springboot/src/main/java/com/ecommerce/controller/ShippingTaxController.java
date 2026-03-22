package com.ecommerce.controller;

import com.ecommerce.dto.request.CreateShippingMethodRequest;
import com.ecommerce.dto.request.CreateTaxRuleRequest;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.entity.ShippingMethod;
import com.ecommerce.entity.TaxRule;
import com.ecommerce.repository.ShippingMethodRepository;
import com.ecommerce.repository.TaxRuleRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/shipping")
@RequiredArgsConstructor
@Tag(name = "Shipping", description = "APIs for shipping method and tax rule management")
public class ShippingTaxController {

    private final ShippingMethodRepository shippingMethodRepository;
    private final TaxRuleRepository taxRuleRepository;

    // ========== Shipping Methods ==========

    @PostMapping("/methods")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a shipping method")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createShippingMethod(
            @Valid @RequestBody CreateShippingMethodRequest request) {
        ShippingMethod method = new ShippingMethod();
        method.setName(request.getName());
        method.setCode(request.getName().toUpperCase().replaceAll("[^A-Z0-9]", "_"));
        method.setDescription(request.getDescription());
        method.setCarrier(request.getCarrier());
        method.setBaseRate(request.getFlatRate() != null ? request.getFlatRate() : BigDecimal.ZERO);
        method.setFreeShippingThreshold(request.getFreeShippingThreshold());
        method.setMinDeliveryDays(request.getEstimatedMinDays() != null ? request.getEstimatedMinDays() : 3);
        method.setMaxDeliveryDays(request.getEstimatedMaxDays() != null ? request.getEstimatedMaxDays() : 7);
        method.setMaxWeight(request.getMaxWeight() != null ? request.getMaxWeight().doubleValue() : 0.0);
        method.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        method.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        method.setTrackingAvailable(request.getTrackingAvailable() != null ? request.getTrackingAvailable() : true);
        method.setSignatureRequired(request.getSignatureRequired() != null ? request.getSignatureRequired() : false);
        method.setInsuranceAvailable(request.getInsuranceAvailable() != null ? request.getInsuranceAvailable() : false);

        ShippingMethod saved = shippingMethodRepository.save(method);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Shipping method created")
                .data(mapShippingMethod(saved))
                .build());
    }

    @PutMapping("/methods/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a shipping method")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateShippingMethod(
            @PathVariable Long id,
            @Valid @RequestBody CreateShippingMethodRequest request) {
        ShippingMethod method = shippingMethodRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Shipping method not found"));
        if (request.getName() != null) method.setName(request.getName());
        if (request.getDescription() != null) method.setDescription(request.getDescription());
        if (request.getCarrier() != null) method.setCarrier(request.getCarrier());
        if (request.getFlatRate() != null) method.setBaseRate(request.getFlatRate());
        if (request.getFreeShippingThreshold() != null) method.setFreeShippingThreshold(request.getFreeShippingThreshold());
        if (request.getEstimatedMinDays() != null) method.setMinDeliveryDays(request.getEstimatedMinDays());
        if (request.getEstimatedMaxDays() != null) method.setMaxDeliveryDays(request.getEstimatedMaxDays());
        if (request.getMaxWeight() != null) method.setMaxWeight(request.getMaxWeight().doubleValue());
        if (request.getSortOrder() != null) method.setSortOrder(request.getSortOrder());

        ShippingMethod saved = shippingMethodRepository.save(method);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
            .success(true)
            .message("Shipping method updated")
            .data(mapShippingMethod(saved))
            .build());
    }

    @GetMapping("/methods")
    @Operation(summary = "Get all shipping methods")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllShippingMethods() {
        List<Map<String, Object>> methods = shippingMethodRepository.findAll().stream()
            .map(this::mapShippingMethod)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder()
            .success(true)
            .data(methods)
            .build());
    }

    @GetMapping("/methods/active")
    @Operation(summary = "Get active shipping methods")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getActiveShippingMethods() {
        List<Map<String, Object>> methods = shippingMethodRepository.findByIsActiveTrueOrderBySortOrderAsc().stream()
            .map(this::mapShippingMethod)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder()
            .success(true)
            .data(methods)
            .build());
    }

    @GetMapping("/methods/{id}")
    @Operation(summary = "Get shipping method by ID")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getShippingMethod(@PathVariable Long id) {
        ShippingMethod method = shippingMethodRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Shipping method not found"));
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
            .success(true)
            .data(mapShippingMethod(method))
            .build());
    }

    @GetMapping("/methods/calculate")
    @Operation(summary = "Calculate shipping cost")
    public ResponseEntity<ApiResponse<BigDecimal>> calculateShippingCost(
            @RequestParam Long methodId,
            @RequestParam BigDecimal orderTotal,
            @RequestParam(required = false) Double weight,
            @RequestParam(required = false) String country) {
        ShippingMethod method = shippingMethodRepository.findById(methodId)
            .orElseThrow(() -> new RuntimeException("Shipping method not found"));

        BigDecimal cost = method.calculateShippingCost(weight, 1, orderTotal);
        return ResponseEntity.ok(ApiResponse.<BigDecimal>builder()
            .success(true)
            .data(cost)
            .build());
    }

    @PatchMapping("/methods/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Toggle shipping method status")
    public ResponseEntity<ApiResponse<Void>> toggleShippingMethod(@PathVariable Long id) {
        ShippingMethod method = shippingMethodRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Shipping method not found"));
        method.setIsActive(!method.getIsActive());
        shippingMethodRepository.save(method);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
            .success(true)
            .message("Shipping method status toggled")
            .build());
    }

    @DeleteMapping("/methods/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete shipping method")
    public ResponseEntity<ApiResponse<Void>> deleteShippingMethod(@PathVariable Long id) {
        shippingMethodRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
            .success(true)
            .message("Shipping method deleted")
            .build());
    }

    // ========== Tax Rules ==========

    @PostMapping("/tax-rules")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a tax rule")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createTaxRule(
            @Valid @RequestBody CreateTaxRuleRequest request) {
        TaxRule rule = new TaxRule();
        rule.setName(request.getName());
        rule.setDescription(request.getDescription());
        rule.setCountry(request.getCountry());
        rule.setState(request.getState());
        rule.setCity(request.getCity());
        rule.setTaxRate(request.getRate() != null ? request.getRate() : BigDecimal.ZERO);
        if (request.getTaxType() != null) {
            try {
                rule.setTaxType(TaxRule.TaxType.valueOf(request.getTaxType()));
            } catch (IllegalArgumentException e) {
                rule.setTaxType(TaxRule.TaxType.SALES_TAX);
            }
        }
        if (request.getPostalCode() != null) {
            rule.setPostalCodeStart(request.getPostalCode());
            rule.setPostalCodeEnd(request.getPostalCode());
        }
        rule.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);
        rule.setIsCompound(request.getIsCompound() != null ? request.getIsCompound() : false);
        rule.setPriority(request.getPriority() != null ? request.getPriority() : 0);
        rule.setAppliesToShipping(request.getAppliesToShipping() != null ? request.getAppliesToShipping() : false);

        TaxRule saved = taxRuleRepository.save(rule);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Tax rule created")
                .data(mapTaxRule(saved))
                .build());
    }

    @PutMapping("/tax-rules/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a tax rule")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateTaxRule(
            @PathVariable Long id,
            @Valid @RequestBody CreateTaxRuleRequest request) {
        TaxRule rule = taxRuleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Tax rule not found"));
        if (request.getName() != null) rule.setName(request.getName());
        if (request.getDescription() != null) rule.setDescription(request.getDescription());
        if (request.getCountry() != null) rule.setCountry(request.getCountry());
        if (request.getState() != null) rule.setState(request.getState());
        if (request.getCity() != null) rule.setCity(request.getCity());
        if (request.getRate() != null) rule.setTaxRate(request.getRate());
        if (request.getTaxType() != null) {
            try {
                rule.setTaxType(TaxRule.TaxType.valueOf(request.getTaxType()));
            } catch (IllegalArgumentException ignored) {}
        }
        if (request.getPriority() != null) rule.setPriority(request.getPriority());

        TaxRule saved = taxRuleRepository.save(rule);
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
            .success(true)
            .message("Tax rule updated")
            .data(mapTaxRule(saved))
            .build());
    }

    @GetMapping("/tax-rules")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all tax rules")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllTaxRules() {
        List<Map<String, Object>> rules = taxRuleRepository.findAll().stream()
            .map(this::mapTaxRule)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder()
            .success(true)
            .data(rules)
            .build());
    }

    @GetMapping("/tax-rules/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get tax rule by ID")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getTaxRule(@PathVariable Long id) {
        TaxRule rule = taxRuleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Tax rule not found"));
        return ResponseEntity.ok(ApiResponse.<Map<String, Object>>builder()
            .success(true)
            .data(mapTaxRule(rule))
            .build());
    }

    @GetMapping("/tax-rules/country/{country}")
    @Operation(summary = "Get tax rules by country")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getTaxRulesByCountry(
            @PathVariable String country) {
        List<Map<String, Object>> rules = taxRuleRepository.findByCountry(country).stream()
            .map(this::mapTaxRule)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder()
            .success(true)
            .data(rules)
            .build());
    }

    @GetMapping("/tax-rules/calculate")
    @Operation(summary = "Calculate tax for an amount")
    public ResponseEntity<ApiResponse<BigDecimal>> calculateTax(
            @RequestParam BigDecimal amount,
            @RequestParam String country,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String category) {
        List<TaxRule> rules;
        if (state != null) {
            rules = taxRuleRepository.findByCountryAndState(country, state);
        } else {
            rules = taxRuleRepository.findByCountry(country);
        }

        BigDecimal taxAmount = BigDecimal.ZERO;
        for (TaxRule rule : rules) {
            taxAmount = taxAmount.add(rule.calculateTax(amount));
            break; // Apply only the highest priority rule
        }

        return ResponseEntity.ok(ApiResponse.<BigDecimal>builder()
            .success(true)
            .data(taxAmount)
            .build());
    }

    @PatchMapping("/tax-rules/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Toggle tax rule status")
    public ResponseEntity<ApiResponse<Void>> toggleTaxRule(@PathVariable Long id) {
        TaxRule rule = taxRuleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Tax rule not found"));
        rule.setIsActive(!rule.getIsActive());
        taxRuleRepository.save(rule);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
            .success(true)
            .message("Tax rule status toggled")
            .build());
    }

    @DeleteMapping("/tax-rules/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a tax rule")
    public ResponseEntity<ApiResponse<Void>> deleteTaxRule(@PathVariable Long id) {
        taxRuleRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
            .success(true)
            .message("Tax rule deleted")
            .build());
    }

    // ========== Response Mapping ==========

    private Map<String, Object> mapShippingMethod(ShippingMethod m) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", m.getId());
        map.put("name", m.getName());
        map.put("code", m.getCode());
        map.put("description", m.getDescription());
        map.put("carrier", m.getCarrier());
        map.put("type", m.getType() != null ? m.getType().name() : null);
        map.put("baseRate", m.getBaseRate());
        map.put("freeShippingThreshold", m.getFreeShippingThreshold());
        map.put("minDeliveryDays", m.getMinDeliveryDays());
        map.put("maxDeliveryDays", m.getMaxDeliveryDays());
        map.put("estimatedDelivery", m.getEstimatedDelivery());
        map.put("maxWeight", m.getMaxWeight());
        map.put("isActive", m.getIsActive());
        map.put("trackingAvailable", m.getTrackingAvailable());
        map.put("sortOrder", m.getSortOrder());
        return map;
    }

    private Map<String, Object> mapTaxRule(TaxRule r) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", r.getId());
        map.put("name", r.getName());
        map.put("description", r.getDescription());
        map.put("country", r.getCountry());
        map.put("state", r.getState());
        map.put("city", r.getCity());
        map.put("taxRate", r.getTaxRate());
        map.put("taxType", r.getTaxType() != null ? r.getTaxType().name() : null);
        map.put("isActive", r.getIsActive());
        map.put("isCompound", r.getIsCompound());
        map.put("priority", r.getPriority());
        map.put("appliesToShipping", r.getAppliesToShipping());
        return map;
    }
}
