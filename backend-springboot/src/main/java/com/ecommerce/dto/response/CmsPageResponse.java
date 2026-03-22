package com.ecommerce.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmsPageResponse {
    private Long id;
    private String title;
    private String slug;
    private String content;
    private String excerpt;
    private String featuredImageUrl;
    private String template;
    private String pageType;
    private Boolean isPublished;
    private String metaTitle;
    private String metaDescription;
    private String metaKeywords;
    private String ogTitle;
    private String ogDescription;
    private String ogImage;
    private String canonicalUrl;
    private Boolean noIndex;
    private Boolean noFollow;
    private Integer sortOrder;
    private Long parentPageId;
    private String parentPageTitle;
    private String customCss;
    private String customJs;
    private Map<String, Object> metadata;
    private Integer viewCount;
    private List<CmsBlockResponse> blocks;
    private List<CmsPageResponse> childPages;
    private String authorName;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CmsBlockResponse {
        private Long id;
        private String blockType;
        private String title;
        private String content;
        private String imageUrl;
        private String videoUrl;
        private String buttonText;
        private String buttonUrl;
        private String backgroundColor;
        private String textColor;
        private Map<String, Object> settings;
        private Integer sortOrder;
    }
}
