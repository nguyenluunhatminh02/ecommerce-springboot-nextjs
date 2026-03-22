package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "return_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReturnRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String returnNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_item_id", nullable = false)
    private OrderItem orderItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ReturnStatus status = ReturnStatus.PENDING;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ReturnReason reason;

    @Column(columnDefinition = "TEXT")
    private String reasonDetails;

    @Column(columnDefinition = "TEXT")
    private String customerNotes;

    @Column(columnDefinition = "TEXT")
    private String adminNotes;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private BigDecimal refundAmount;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private RefundMethod refundMethod = RefundMethod.ORIGINAL_PAYMENT;

    @Column(columnDefinition = "TEXT")
    private String images; // JSON array of image URLs

    private String trackingNumber;

    private String carrier;

    private String returnLabel; // URL to return label

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "processed_by")
    private User processedBy;

    private LocalDateTime approvedAt;

    private LocalDateTime shippedAt;

    private LocalDateTime receivedAt;

    private LocalDateTime inspectedAt;

    private LocalDateTime refundedAt;

    private LocalDateTime rejectedAt;

    private String rejectionReason;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ItemCondition receivedCondition = ItemCondition.UNKNOWN;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum ReturnStatus {
        PENDING, APPROVED, REJECTED, SHIPPED, RECEIVED, INSPECTING, REFUNDED, COMPLETED, CANCELLED
    }

    public enum ReturnReason {
        DEFECTIVE, WRONG_ITEM, NOT_AS_DESCRIBED, CHANGED_MIND, TOO_LARGE, TOO_SMALL,
        DAMAGED_IN_SHIPPING, LATE_DELIVERY, DUPLICATE_ORDER, BETTER_PRICE_FOUND, OTHER
    }

    public enum RefundMethod {
        ORIGINAL_PAYMENT, STORE_CREDIT, WALLET, BANK_TRANSFER, EXCHANGE
    }

    public enum ItemCondition {
        UNKNOWN, LIKE_NEW, GOOD, FAIR, POOR, DAMAGED
    }
}
