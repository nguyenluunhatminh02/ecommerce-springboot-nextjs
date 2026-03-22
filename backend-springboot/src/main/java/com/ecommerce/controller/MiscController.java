package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.entity.MediaFile;
import com.ecommerce.entity.PriceAlert;
import com.ecommerce.entity.RecentlyViewed;
import com.ecommerce.repository.MediaFileRepository;
import com.ecommerce.repository.PriceAlertRepository;
import com.ecommerce.repository.RecentlyViewedRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Miscellaneous", description = "APIs for price alerts, recently viewed, and media files")
public class MiscController {

    private final PriceAlertRepository priceAlertRepository;
    private final RecentlyViewedRepository recentlyViewedRepository;
    private final MediaFileRepository mediaFileRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // ========== Price Alerts (current user) ==========

    @GetMapping("/price-alerts")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user's price alerts")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMyPriceAlerts(
            @CurrentUser UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<PriceAlert> alerts = priceAlertRepository.findByUserId(principal.getId(), PageRequest.of(page, size));
        List<Map<String, Object>> result = alerts.getContent().stream()
                .map(alert -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", alert.getId());
                    map.put("targetPrice", alert.getTargetPrice());
                    map.put("currentPrice", alert.getCurrentPrice());
                    map.put("status", alert.getStatus().name());
                    map.put("alertType", alert.getAlertType().name());
                    map.put("createdAt", alert.getCreatedAt());
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder()
                .success(true)
                .data(result)
                .build());
    }

    // ========== Price Alerts ==========

    @PostMapping("/price-alerts")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create a price alert")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createPriceAlert(
            @RequestBody Map<String, Object> request) {

        UUID productId = request.get("productId") != null ? UUID.fromString(request.get("productId").toString()) : null;
        BigDecimal targetPrice = request.get("targetPrice") != null ?
                new BigDecimal(request.get("targetPrice").toString()) : null;

        if (productId == null || targetPrice == null) {
            throw new IllegalArgumentException("productId and targetPrice are required");
        }

        PriceAlert alert = new PriceAlert();
        alert.setTargetPrice(targetPrice);
        alert.setCurrentPrice(targetPrice);
        alert.setStatus(PriceAlert.AlertStatus.ACTIVE);
        alert.setAlertType(PriceAlert.AlertType.PRICE_DROP);
        alert.setEmailNotification(true);
        alert.setPushNotification(true);

        PriceAlert saved = priceAlertRepository.save(alert);

        Map<String, Object> response = new HashMap<>();
        response.put("id", saved.getId());
        response.put("targetPrice", saved.getTargetPrice());
        response.put("currentPrice", saved.getCurrentPrice());
        response.put("status", saved.getStatus().name());
        response.put("createdAt", saved.getCreatedAt());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<Map<String, Object>>builder()
                        .success(true)
                        .message("Price alert created")
                        .data(response)
                        .build());
    }

    @GetMapping("/price-alerts/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get user's price alerts")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getUserPriceAlerts(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<PriceAlert> alerts = priceAlertRepository.findByUserId(userId, PageRequest.of(page, size));
        List<Map<String, Object>> result = alerts.getContent().stream()
                .map(alert -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", alert.getId());
                    map.put("targetPrice", alert.getTargetPrice());
                    map.put("currentPrice", alert.getCurrentPrice());
                    map.put("status", alert.getStatus().name());
                    map.put("alertType", alert.getAlertType().name());
                    map.put("createdAt", alert.getCreatedAt());
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.<List<Map<String, Object>>>builder()
                .success(true)
                .data(result)
                .build());
    }

    @DeleteMapping("/price-alerts/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete a price alert")
    public ResponseEntity<ApiResponse<Void>> deletePriceAlert(@PathVariable Long id) {
        priceAlertRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Price alert deleted"));
    }

    @PatchMapping("/price-alerts/{id}/toggle")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Toggle price alert status")
    public ResponseEntity<ApiResponse<Void>> togglePriceAlert(@PathVariable Long id) {
        PriceAlert alert = priceAlertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Price alert not found"));
        if (alert.getStatus() == PriceAlert.AlertStatus.ACTIVE) {
            alert.setStatus(PriceAlert.AlertStatus.CANCELLED);
        } else {
            alert.setStatus(PriceAlert.AlertStatus.ACTIVE);
        }
        priceAlertRepository.save(alert);
        return ResponseEntity.ok(ApiResponse.success("Price alert toggled"));
    }

    // ========== Recently Viewed (current user) ==========

    @PostMapping("/recently-viewed/{productId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Track recently viewed product for current user")
    public ResponseEntity<ApiResponse<Void>> trackMyRecentlyViewed(
            @CurrentUser UserPrincipal principal,
            @PathVariable UUID productId) {
        RecentlyViewed existing = recentlyViewedRepository.findByUserIdAndProductId(principal.getId(), productId)
                .orElse(null);

        if (existing != null) {
            existing.setLastViewedAt(LocalDateTime.now());
            existing.setViewCount(existing.getViewCount() + 1);
            recentlyViewedRepository.save(existing);
        } else {
            RecentlyViewed viewed = new RecentlyViewed();
            viewed.setLastViewedAt(LocalDateTime.now());
            viewed.setViewCount(1);
            recentlyViewedRepository.save(viewed);
        }
        return ResponseEntity.ok(ApiResponse.success("Tracked"));
    }

    @GetMapping("/recently-viewed")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user's recently viewed products")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMyRecentlyViewed(
            @CurrentUser UserPrincipal principal,
            @RequestParam(defaultValue = "20") int limit) {
        List<Map<String, Object>> viewed = recentlyViewedRepository
                .findByUserIdOrderByLastViewedAtDesc(principal.getId(), PageRequest.of(0, limit))
                .getContent().stream()
                .map(rv -> {
                    Map<String, Object> map = new HashMap<>();
                    if (rv.getProduct() != null) {
                        map.put("productId", rv.getProduct().getId());
                        map.put("productName", rv.getProduct().getName());
                        map.put("productSlug", rv.getProduct().getSlug());
                        map.put("productPrice", rv.getProduct().getPrice());
                    }
                    map.put("lastViewedAt", rv.getLastViewedAt());
                    map.put("viewCount", rv.getViewCount());
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(viewed));
    }

    @DeleteMapping("/recently-viewed")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Clear current user's recently viewed history")
    public ResponseEntity<ApiResponse<Void>> clearMyRecentlyViewed(@CurrentUser UserPrincipal principal) {
        recentlyViewedRepository.deleteAllByUserId(principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Recently viewed history cleared"));
    }

    // ========== Recently Viewed ==========

    @PostMapping("/recently-viewed")
    @Operation(summary = "Track recently viewed product")
    public ResponseEntity<ApiResponse<Void>> trackRecentlyViewed(
            @RequestParam UUID userId,
            @RequestParam UUID productId) {
        RecentlyViewed existing = recentlyViewedRepository.findByUserIdAndProductId(userId, productId)
                .orElse(null);

        if (existing != null) {
            existing.setLastViewedAt(LocalDateTime.now());
            existing.setViewCount(existing.getViewCount() + 1);
            recentlyViewedRepository.save(existing);
        } else {
            RecentlyViewed viewed = new RecentlyViewed();
            viewed.setLastViewedAt(LocalDateTime.now());
            viewed.setViewCount(1);
            recentlyViewedRepository.save(viewed);
        }

        return ResponseEntity.ok(ApiResponse.success("Tracked"));
    }

    @GetMapping("/recently-viewed/{userId}")
    @Operation(summary = "Get recently viewed products")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getRecentlyViewed(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "20") int limit) {
        List<Map<String, Object>> viewed = recentlyViewedRepository
                .findByUserIdOrderByLastViewedAtDesc(userId, PageRequest.of(0, limit))
                .getContent().stream()
                .map(rv -> {
                    Map<String, Object> map = new HashMap<>();
                    if (rv.getProduct() != null) {
                        map.put("productId", rv.getProduct().getId());
                        map.put("productName", rv.getProduct().getName());
                        map.put("productSlug", rv.getProduct().getSlug());
                        map.put("productPrice", rv.getProduct().getPrice());
                    }
                    map.put("lastViewedAt", rv.getLastViewedAt());
                    map.put("viewCount", rv.getViewCount());
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(viewed));
    }

    @DeleteMapping("/recently-viewed/{userId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Clear recently viewed history")
    public ResponseEntity<ApiResponse<Void>> clearRecentlyViewed(@PathVariable UUID userId) {
        recentlyViewedRepository.deleteAllByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Recently viewed history cleared"));
    }

    // ========== Media Files ==========

    @PostMapping("/media")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Upload a media file")
    public ResponseEntity<ApiResponse<Map<String, Object>>> uploadMedia(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String folder,
            @RequestParam(required = false) String altText) {
        MediaFile mediaFile = new MediaFile();
        mediaFile.setFileName(file.getOriginalFilename());
        mediaFile.setOriginalFileName(file.getOriginalFilename());
        mediaFile.setMimeType(file.getContentType());
        mediaFile.setFileSize(file.getSize());
        mediaFile.setFolder(folder != null ? folder : "uploads");
        mediaFile.setAltText(altText);
        mediaFile.setFilePath("/uploads/" + (folder != null ? folder + "/" : "") + file.getOriginalFilename());
        mediaFile.setFileUrl("/uploads/" + (folder != null ? folder + "/" : "") + file.getOriginalFilename());
        mediaFile.setMediaType(MediaFile.MediaType.IMAGE);
        mediaFile.setStorageType("LOCAL");
        mediaFile.setIsPublic(true);

        MediaFile saved = mediaFileRepository.save(mediaFile);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<Map<String, Object>>builder()
                        .success(true)
                        .message("File uploaded successfully")
                        .data(mapToMediaResponse(saved))
                        .build());
    }

    @GetMapping("/media")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Get all media files")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllMedia(
            @RequestParam(required = false) String folder,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Page<MediaFile> files;
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        if (folder != null && !folder.isEmpty()) {
            files = mediaFileRepository.findByFolder(folder, pageRequest);
        } else {
            files = mediaFileRepository.findAll(pageRequest);
        }

        List<Map<String, Object>> responses = files.getContent().stream()
                .map(this::mapToMediaResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/media/{id}")
    @Operation(summary = "Get media file by ID")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMedia(@PathVariable Long id) {
        MediaFile file = mediaFileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Media file not found"));
        return ResponseEntity.ok(ApiResponse.success(mapToMediaResponse(file)));
    }

    @PutMapping("/media/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Update media file metadata")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateMedia(
            @PathVariable Long id,
            @RequestParam(required = false) String altText,
            @RequestParam(required = false) String folder,
            @RequestParam(required = false) String title) {
        MediaFile file = mediaFileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Media file not found"));
        if (altText != null) file.setAltText(altText);
        if (folder != null) file.setFolder(folder);
        if (title != null) file.setTitle(title);

        MediaFile saved = mediaFileRepository.save(file);
        return ResponseEntity.ok(ApiResponse.success(mapToMediaResponse(saved)));
    }

    @DeleteMapping("/media/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a media file")
    public ResponseEntity<ApiResponse<Void>> deleteMedia(@PathVariable Long id) {
        mediaFileRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Media file deleted"));
    }

    @GetMapping("/media/search")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SELLER')")
    @Operation(summary = "Search media files")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> searchMedia(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Page<MediaFile> files = mediaFileRepository.search(keyword, PageRequest.of(page, size));
        List<Map<String, Object>> responses = files.getContent().stream()
                .map(this::mapToMediaResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    private Map<String, Object> mapToMediaResponse(MediaFile file) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", file.getId());
        map.put("fileName", file.getFileName());
        map.put("originalFileName", file.getOriginalFileName());
        map.put("fileUrl", file.getFileUrl());
        map.put("thumbnailUrl", file.getThumbnailUrl());
        map.put("mimeType", file.getMimeType());
        map.put("mediaType", file.getMediaType() != null ? file.getMediaType().name() : null);
        map.put("fileSize", file.getFileSize());
        map.put("folder", file.getFolder());
        map.put("altText", file.getAltText());
        map.put("title", file.getTitle());
        map.put("description", file.getDescription());
        map.put("isPublic", file.getIsPublic());
        map.put("createdAt", file.getCreatedAt());
        map.put("updatedAt", file.getUpdatedAt());
        return map;
    }
}
