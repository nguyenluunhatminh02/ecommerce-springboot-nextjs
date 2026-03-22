package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loyalty_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoyaltyTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loyalty_member_id", nullable = false)
    private LoyaltyMember loyaltyMember;

    @Column(nullable = false)
    private BigDecimal points;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @Column(nullable = false)
    private String description;

    private String referenceType; // ORDER, REVIEW, REFERRAL, SIGNUP, BIRTHDAY, ADMIN

    private String referenceId;

    @Column(nullable = false)
    private BigDecimal balanceAfter;

    private LocalDateTime expiresAt;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isExpired = false;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum TransactionType {
        EARN, REDEEM, EXPIRE, ADJUST, REFUND, BONUS, SIGNUP_BONUS, REFERRAL_BONUS, BIRTHDAY_BONUS
    }
}
