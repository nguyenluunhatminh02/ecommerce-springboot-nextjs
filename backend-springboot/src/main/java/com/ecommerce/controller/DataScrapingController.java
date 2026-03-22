package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.service.DataSeedingService;
import com.ecommerce.service.MLIntegrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin/scraping")
@RequiredArgsConstructor
@Tag(name = "Data Scraping", description = "Admin endpoints for managing data scraping and seeding")
public class DataScrapingController {

    private final DataSeedingService dataSeedingService;
    private final MLIntegrationService mlIntegrationService;
    private final RestTemplate restTemplate;

    @Value("${app.scraper-service.url:http://localhost:8002}")
    private String scraperServiceUrl;

    @PostMapping("/start")
    @Operation(summary = "Trigger scraping from a specific source")
    public ResponseEntity<ApiResponse<Map<String, Object>>> startScraping(
            @RequestParam String source,
            @RequestParam(defaultValue = "100") int maxProducts) {
        try {
            Map<String, Object> request = Map.of(
                    "source", source,
                    "max_products", maxProducts,
                    "keywords", new String[]{}
            );

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(
                    scraperServiceUrl + "/api/v1/scrape/start", request, Map.class);

            return ResponseEntity.ok(ApiResponse.success("Scraping job started", response));
        } catch (Exception e) {
            log.error("Failed to start scraping: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to start scraping: " + e.getMessage()));
        }
    }

    @PostMapping("/start-all")
    @Operation(summary = "Trigger scraping from all sources (Shopee + Tiki)")
    public ResponseEntity<ApiResponse<Object>> startScrapingAll() {
        try {
            Object response = restTemplate.postForObject(
                    scraperServiceUrl + "/api/v1/scrape/start-all", null, Object.class);
            return ResponseEntity.ok(ApiResponse.success("Scraping started for all sources", response));
        } catch (Exception e) {
            log.error("Failed to start scraping: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to start scraping: " + e.getMessage()));
        }
    }

    @GetMapping("/status/{jobId}")
    @Operation(summary = "Get scraping job status")
    public ResponseEntity<ApiResponse<Object>> getJobStatus(@PathVariable String jobId) {
        try {
            Object response = restTemplate.getForObject(
                    scraperServiceUrl + "/api/v1/scrape/status/" + jobId, Object.class);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            log.error("Failed to get job status: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to get job status: " + e.getMessage()));
        }
    }

    @GetMapping("/jobs")
    @Operation(summary = "List all scraping jobs")
    public ResponseEntity<ApiResponse<Object>> listJobs() {
        try {
            Object response = restTemplate.getForObject(
                    scraperServiceUrl + "/api/v1/scrape/jobs", Object.class);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Scraper service unavailable: " + e.getMessage()));
        }
    }

    @GetMapping("/seeding-stats")
    @Operation(summary = "Get data seeding statistics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSeedingStats() {
        return ResponseEntity.ok(ApiResponse.success(dataSeedingService.getStats()));
    }

    @PostMapping("/retrain-ml")
    @Operation(summary = "Trigger ML model retraining after data seeding")
    public ResponseEntity<ApiResponse<Map<String, Object>>> retrainML(
            @RequestParam(defaultValue = "all") String algorithm) {
        try {
            Map<String, Object> trainRequest = Map.of(
                    "algorithm", algorithm,
                    "force_retrain", true
            );

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(
                    mlIntegrationService.getHealthStatus().containsKey("status")
                            ? "http://localhost:8000/api/v1/training/train"
                            : "http://localhost:8000/api/v1/training/train",
                    trainRequest, Map.class);

            return ResponseEntity.ok(ApiResponse.success("ML retraining triggered", response));
        } catch (Exception e) {
            log.error("Failed to trigger ML retraining: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to trigger ML retraining: " + e.getMessage()));
        }
    }

    @PostMapping("/seed-and-retrain")
    @Operation(summary = "Start scraping from all sources and trigger ML retraining when done")
    public ResponseEntity<ApiResponse<Map<String, Object>>> seedAndRetrain() {
        Map<String, Object> result = new LinkedHashMap<>();

        // Start scraping
        try {
            Object scrapingResponse = restTemplate.postForObject(
                    scraperServiceUrl + "/api/v1/scrape/seed-direct", null, Object.class);
            result.put("scraping", scrapingResponse);
            result.put("scrapingStatus", "started");
        } catch (Exception e) {
            result.put("scrapingStatus", "failed");
            result.put("scrapingError", e.getMessage());
        }

        // Note: ML retraining should be triggered after scraping completes
        result.put("mlRetraining", "Use POST /api/v1/admin/scraping/retrain-ml after scraping completes");
        result.put("seedingStats", dataSeedingService.getStats());

        return ResponseEntity.ok(ApiResponse.success("Scraping and seeding pipeline started", result));
    }
}
