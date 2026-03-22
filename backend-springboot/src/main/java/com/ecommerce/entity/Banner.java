package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "banners", indexes = {
    @Index(name = "idx_banner_position", columnList = "position"),
    @Index(name = "idx_banner_active", columnList = "is_active")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Banner extends BaseEntity {

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "subtitle", length = 500)
    private String subtitle;

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(name = "mobile_image_url", length = 500)
    private String mobileImageUrl;

    @Column(name = "link", length = 500)
    private String link;

    @Column(name = "position", length = 50)
    private String position; // HOME_HERO, HOME_SIDEBAR, CATEGORY_TOP, etc.

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "starts_at")
    private java.time.LocalDateTime startsAt;

    @Column(name = "expires_at")
    private java.time.LocalDateTime expiresAt;

    @Column(name = "click_count")
    @Builder.Default
    private Long clickCount = 0L;

    @Column(name = "view_count")
    @Builder.Default
    private Long viewCount = 0L;
}
