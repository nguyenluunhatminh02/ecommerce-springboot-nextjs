package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "analytics_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EventType eventType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private String sessionId;

    private String visitorId;

    private UUID productId;

    private UUID categoryId;

    private UUID orderId;

    private UUID shopId;

    private String searchQuery;

    private String pageUrl;

    private String referrerUrl;

    private String source; // DIRECT, SEARCH, SOCIAL, EMAIL, AFFILIATE

    private String medium;

    private String campaign;

    private String deviceType; // DESKTOP, MOBILE, TABLET

    private String browser;

    private String operatingSystem;

    private String screenResolution;

    private String ipAddress;

    private String country;

    private String city;

    private String region;

    private BigDecimal revenue;

    private Integer quantity;

    @Column(columnDefinition = "TEXT")
    private String metadata; // JSON

    private Long duration; // in milliseconds

    @Column(nullable = false)
    private LocalDate eventDate;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum EventType {
        PAGE_VIEW, PRODUCT_VIEW, PRODUCT_CLICK, ADD_TO_CART, REMOVE_FROM_CART,
        BEGIN_CHECKOUT, PURCHASE, REFUND, SEARCH, CATEGORY_VIEW,
        WISHLIST_ADD, WISHLIST_REMOVE, REVIEW_SUBMIT, SHARE,
        LOGIN, REGISTER, LOGOUT, PROFILE_UPDATE,
        COUPON_APPLY, COUPON_REMOVE, NEWSLETTER_SUBSCRIBE,
        BANNER_CLICK, PROMOTION_VIEW, FLASH_SALE_VIEW,
        CHAT_START, SUPPORT_TICKET_CREATE
    }
}
