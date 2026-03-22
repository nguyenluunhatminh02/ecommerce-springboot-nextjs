package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "cms_pages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmsPage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String excerpt;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String htmlContent;

    private String featuredImage;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PageStatus status = PageStatus.DRAFT;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PageType pageType = PageType.CUSTOM;

    @Column(nullable = false)
    @Builder.Default
    private String template = "default";

    @Column(nullable = false)
    @Builder.Default
    private Boolean showInNavigation = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean showInFooter = false;

    @Column(nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private CmsPage parent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    private LocalDateTime publishedAt;

    private String metaTitle;

    @Column(columnDefinition = "TEXT")
    private String metaDescription;

    private String metaKeywords;

    @Column(nullable = false)
    @Builder.Default
    private Long viewCount = 0L;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum PageStatus {
        DRAFT, PUBLISHED, ARCHIVED, SCHEDULED
    }

    public enum PageType {
        CUSTOM, ABOUT, CONTACT, FAQ, PRIVACY_POLICY, TERMS_OF_SERVICE,
        RETURN_POLICY, SHIPPING_POLICY, COOKIE_POLICY, LANDING_PAGE
    }
}
