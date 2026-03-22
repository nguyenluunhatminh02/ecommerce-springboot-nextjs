package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCmsPageRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 2, max = 300)
    private String title;

    @NotBlank(message = "Slug is required")
    @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$", message = "Slug must be URL-friendly")
    private String slug;

    @NotBlank(message = "Content is required")
    private String content;

    private String excerpt;

    private String featuredImageUrl;

    private String template; // DEFAULT, FULL_WIDTH, SIDEBAR, LANDING, CUSTOM

    @NotBlank(message = "Page type is required")
    private String pageType; // PAGE, LANDING, FAQ, POLICY, ABOUT, CONTACT

    private Boolean isPublished = false;

    private String metaTitle;

    private String metaDescription;

    private String metaKeywords;

    private String ogTitle;

    private String ogDescription;

    private String ogImage;

    private String canonicalUrl;

    private Boolean noIndex = false;

    private Boolean noFollow = false;

    private Integer sortOrder;

    private Long parentPageId;

    private String customCss;

    private String customJs;

    private Map<String, Object> metadata;

    private List<CmsBlockRequest> blocks;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CmsBlockRequest {

        @NotBlank(message = "Block type is required")
        private String blockType; // HERO, TEXT, IMAGE, VIDEO, GALLERY, CTA, TESTIMONIAL, FAQ, FEATURE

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
