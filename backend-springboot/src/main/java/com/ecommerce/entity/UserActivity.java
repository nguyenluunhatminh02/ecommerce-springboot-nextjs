package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_activities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ActivityType activityType;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String entityType;

    private Long entityId;

    private String ipAddress;

    private String userAgent;

    private String deviceType;

    private String browser;

    private String operatingSystem;

    private String location;

    @Column(columnDefinition = "TEXT")
    private String metadata; // JSON additional data

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum ActivityType {
        LOGIN, LOGOUT, REGISTER, PASSWORD_CHANGE, PROFILE_UPDATE,
        ORDER_PLACED, ORDER_CANCELLED, ORDER_RETURNED,
        PRODUCT_VIEWED, PRODUCT_SEARCHED, ADD_TO_CART, REMOVE_FROM_CART,
        WISHLIST_ADD, WISHLIST_REMOVE, REVIEW_SUBMITTED, REVIEW_UPDATED,
        ADDRESS_ADDED, ADDRESS_UPDATED, ADDRESS_DELETED,
        PAYMENT_METHOD_ADDED, PAYMENT_METHOD_REMOVED,
        COUPON_APPLIED, GIFT_CARD_REDEEMED,
        SUPPORT_TICKET_CREATED, CHAT_INITIATED,
        SUBSCRIPTION_CREATED, SUBSCRIPTION_CANCELLED,
        ACCOUNT_DEACTIVATED, ACCOUNT_REACTIVATED, ACCOUNT_DELETED
    }
}
