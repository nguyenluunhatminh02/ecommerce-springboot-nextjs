package com.ecommerce.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "gift_cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GiftCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private BigDecimal initialBalance;

    @Column(nullable = false)
    private BigDecimal currentBalance;

    @Column(nullable = false)
    @Builder.Default
    private String currency = "USD";

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private GiftCardStatus status = GiftCardStatus.ACTIVE;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private GiftCardType type = GiftCardType.STANDARD;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchased_by")
    private User purchasedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id")
    private User recipient;

    private String recipientEmail;

    private String recipientName;

    private String senderName;

    @Column(columnDefinition = "TEXT")
    private String personalMessage;

    private String templateDesign;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isDigital = true;

    private LocalDateTime activatedAt;

    private LocalDateTime expiresAt;

    private LocalDateTime lastUsedAt;

    @Column(nullable = false)
    @Builder.Default
    private Boolean notificationSent = false;

    @JsonIgnore
    @OneToMany(mappedBy = "giftCard", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<GiftCardTransaction> transactions = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order purchaseOrder;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public boolean isValid() {
        return status == GiftCardStatus.ACTIVE &&
               currentBalance.compareTo(BigDecimal.ZERO) > 0 &&
               (expiresAt == null || expiresAt.isAfter(LocalDateTime.now()));
    }

    public BigDecimal deduct(BigDecimal amount) {
        if (amount.compareTo(currentBalance) > 0) {
            BigDecimal deducted = currentBalance;
            currentBalance = BigDecimal.ZERO;
            status = GiftCardStatus.DEPLETED;
            lastUsedAt = LocalDateTime.now();
            return deducted;
        }
        currentBalance = currentBalance.subtract(amount);
        if (currentBalance.compareTo(BigDecimal.ZERO) == 0) {
            status = GiftCardStatus.DEPLETED;
        }
        lastUsedAt = LocalDateTime.now();
        return amount;
    }

    public void refund(BigDecimal amount) {
        currentBalance = currentBalance.add(amount);
        if (status == GiftCardStatus.DEPLETED) {
            status = GiftCardStatus.ACTIVE;
        }
    }

    public enum GiftCardStatus {
        ACTIVE, DEPLETED, EXPIRED, SUSPENDED, CANCELLED
    }

    public enum GiftCardType {
        STANDARD, PREMIUM, CORPORATE, PROMOTIONAL
    }
}
