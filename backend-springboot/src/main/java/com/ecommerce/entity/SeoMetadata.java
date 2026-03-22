package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "seo_metadata")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeoMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String entityType; // PRODUCT, CATEGORY, BRAND, SHOP, PAGE, BLOG

    @Column(nullable = false)
    private Long entityId;

    @Column(nullable = false)
    private String slug;

    private String metaTitle;

    @Column(columnDefinition = "TEXT")
    private String metaDescription;

    @Column(columnDefinition = "TEXT")
    private String metaKeywords;

    private String canonicalUrl;

    private String ogTitle;

    @Column(columnDefinition = "TEXT")
    private String ogDescription;

    private String ogImage;

    private String ogType;

    private String twitterCard;

    private String twitterTitle;

    @Column(columnDefinition = "TEXT")
    private String twitterDescription;

    private String twitterImage;

    @Column(columnDefinition = "TEXT")
    private String structuredData; // JSON-LD

    @Column(nullable = false)
    @Builder.Default
    private Boolean noIndex = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean noFollow = false;

    private String hrefLang;

    private String alternateUrls; // JSON

    @Column(nullable = false)
    @Builder.Default
    private Integer priority = 5; // sitemap priority 1-10

    @Builder.Default
    private String changeFrequency = "weekly"; // always, hourly, daily, weekly, monthly, yearly, never

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public String getRobotsMeta() {
        StringBuilder robots = new StringBuilder();
        if (noIndex) robots.append("noindex");
        if (noFollow) {
            if (robots.length() > 0) robots.append(", ");
            robots.append("nofollow");
        }
        return robots.length() > 0 ? robots.toString() : "index, follow";
    }
}
