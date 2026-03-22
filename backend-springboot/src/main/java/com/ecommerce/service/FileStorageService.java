package com.ecommerce.service;

import com.ecommerce.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket-name:ecommerce-uploads}")
    private String bucketName;

    @Value("${aws.s3.region:us-east-1}")
    private String region;

    @Value("${file.upload.max-size:10485760}") // 10MB default
    private long maxFileSize;

    @Value("${file.upload.local-dir:uploads}")
    private String localUploadDir;

    private static final Set<String> ALLOWED_IMAGE_TYPES = Set.of(
        "image/jpeg", "image/png", "image/gif", "image/webp", "image/svg+xml"
    );

    private static final Set<String> ALLOWED_DOCUMENT_TYPES = Set.of(
        "application/pdf", "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    public String uploadImage(MultipartFile file, String folder) {
        validateFile(file, ALLOWED_IMAGE_TYPES);
        return uploadToS3(file, folder);
    }

    public String uploadDocument(MultipartFile file, String folder) {
        validateFile(file, ALLOWED_DOCUMENT_TYPES);
        return uploadToS3(file, folder);
    }

    public List<String> uploadMultipleImages(MultipartFile[] files, String folder) {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            urls.add(uploadImage(file, folder));
        }
        return urls;
    }

    public String uploadToS3(MultipartFile file, String folder) {
        try {
            String key = generateKey(folder, file.getOriginalFilename());
            String contentType = file.getContentType();

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(contentType)
                .contentLength(file.getSize())
                .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

            String url = String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, key);
            log.info("File uploaded to S3: {}", url);
            return url;

        } catch (Exception e) {
            log.error("Failed to upload file to S3: {}", e.getMessage());
            // Fallback to local storage
            return uploadToLocal(file, folder);
        }
    }

    public String uploadToLocal(MultipartFile file, String folder) {
        try {
            Path uploadPath = Path.of(localUploadDir, folder);
            Files.createDirectories(uploadPath);

            String fileName = generateFileName(file.getOriginalFilename());
            Path filePath = uploadPath.resolve(fileName);

            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String url = "/uploads/" + folder + "/" + fileName;
            log.info("File uploaded locally: {}", url);
            return url;

        } catch (IOException e) {
            throw new BadRequestException("Failed to store file: " + e.getMessage());
        }
    }

    public void deleteFile(String fileUrl) {
        try {
            if (fileUrl.contains("s3.amazonaws.com")) {
                String key = extractKeyFromUrl(fileUrl);
                DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
                s3Client.deleteObject(deleteObjectRequest);
                log.info("File deleted from S3: {}", key);
            } else {
                // Delete local file
                Path filePath = Path.of(fileUrl.replace("/uploads/", localUploadDir + "/"));
                Files.deleteIfExists(filePath);
                log.info("File deleted locally: {}", filePath);
            }
        } catch (Exception e) {
            log.error("Failed to delete file: {}", e.getMessage());
        }
    }

    public void deleteMultipleFiles(List<String> fileUrls) {
        for (String url : fileUrls) {
            deleteFile(url);
        }
    }

    public String getPresignedUrl(String key, int expirationMinutes) {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

            // For presigned URLs, you'd typically use S3Presigner
            // Simplified: return direct URL
            return String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, key);
        } catch (Exception e) {
            log.error("Failed to generate presigned URL: {}", e.getMessage());
            throw new BadRequestException("Failed to generate download URL");
        }
    }

    private void validateFile(MultipartFile file, Set<String> allowedTypes) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        if (file.getSize() > maxFileSize) {
            throw new BadRequestException("File size exceeds the maximum allowed size of " + (maxFileSize / 1024 / 1024) + "MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !allowedTypes.contains(contentType)) {
            throw new BadRequestException("File type not allowed: " + contentType);
        }
    }

    private String generateKey(String folder, String originalFilename) {
        String extension = getFileExtension(originalFilename);
        return folder + "/" + UUID.randomUUID() + extension;
    }

    private String generateFileName(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        return UUID.randomUUID() + extension;
    }

    private String getFileExtension(String filename) {
        if (filename == null) return "";
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(lastDot) : "";
    }

    private String extractKeyFromUrl(String url) {
        String prefix = String.format("https://%s.s3.%s.amazonaws.com/", bucketName, region);
        return url.replace(prefix, "");
    }
}
