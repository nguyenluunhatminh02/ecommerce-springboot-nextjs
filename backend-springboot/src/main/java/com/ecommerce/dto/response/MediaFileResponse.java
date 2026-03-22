package com.ecommerce.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaFileResponse {
    private Long id;
    private String fileName;
    private String originalFileName;
    private String filePath;
    private String fileUrl;
    private String thumbnailUrl;
    private String mimeType;
    private String fileType; // IMAGE, VIDEO, DOCUMENT, AUDIO, OTHER
    private Long fileSize;
    private String fileSizeFormatted;
    private Integer width;
    private Integer height;
    private Integer duration; // for video/audio in seconds
    private String alt;
    private String title;
    private String description;
    private String folder;
    private Map<String, Object> metadata;
    private Boolean isPublic;
    private Integer usageCount;
    private String uploadedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
