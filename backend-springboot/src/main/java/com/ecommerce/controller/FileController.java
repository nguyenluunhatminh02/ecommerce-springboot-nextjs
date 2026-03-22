package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload/image")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> uploadImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "general") String folder) {
        String url = fileStorageService.uploadImage(file, folder);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Image uploaded", url));
    }

    @PostMapping("/upload/document")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "documents") String folder) {
        String url = fileStorageService.uploadDocument(file, folder);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Document uploaded", url));
    }

    @PostMapping("/upload/multiple")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> uploadMultipleFiles(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(defaultValue = "general") String folder) {
        List<String> urls = fileStorageService.uploadMultipleImages(files.toArray(new MultipartFile[0]), folder);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Files uploaded", urls));
    }

    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteFile(@RequestParam String fileUrl) {
        fileStorageService.deleteFile(fileUrl);
        return ResponseEntity.ok(ApiResponse.success("File deleted", null));
    }

    @PostMapping("/upload/avatar")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<String>> uploadAvatar(
            @CurrentUser UserPrincipal principal,
            @RequestParam("file") MultipartFile file) {
        String url = fileStorageService.uploadImage(file, "avatars/" + principal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Avatar uploaded", url));
    }

    @PostMapping("/upload/product-images")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<String>>> uploadProductImages(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam String productId) {
        List<String> urls = fileStorageService.uploadMultipleImages(files.toArray(new MultipartFile[0]), "products/" + productId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Product images uploaded", urls));
    }
}
