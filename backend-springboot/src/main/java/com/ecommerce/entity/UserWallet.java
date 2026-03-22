package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_wallets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserWallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal frozenBalance = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private String currency = "USD";

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal totalDeposited = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal totalWithdrawn = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal totalSpent = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal totalRefunded = BigDecimal.ZERO;

    private String pin; // hashed

    @Column(nullable = false)
    @Builder.Default
    private Boolean pinEnabled = false;

    private LocalDateTime lastTransactionAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public BigDecimal getAvailableBalance() {
        return balance.subtract(frozenBalance);
    }

    public void deposit(BigDecimal amount) {
        this.balance = this.balance.add(amount);
        this.totalDeposited = this.totalDeposited.add(amount);
        this.lastTransactionAt = LocalDateTime.now();
    }

    public void withdraw(BigDecimal amount) {
        if (amount.compareTo(getAvailableBalance()) > 0) {
            throw new IllegalArgumentException("Insufficient available balance");
        }
        this.balance = this.balance.subtract(amount);
        this.totalWithdrawn = this.totalWithdrawn.add(amount);
        this.lastTransactionAt = LocalDateTime.now();
    }

    public void spend(BigDecimal amount) {
        if (amount.compareTo(getAvailableBalance()) > 0) {
            throw new IllegalArgumentException("Insufficient available balance");
        }
        this.balance = this.balance.subtract(amount);
        this.totalSpent = this.totalSpent.add(amount);
        this.lastTransactionAt = LocalDateTime.now();
    }

    public void refund(BigDecimal amount) {
        this.balance = this.balance.add(amount);
        this.totalRefunded = this.totalRefunded.add(amount);
        this.lastTransactionAt = LocalDateTime.now();
    }

    public void freeze(BigDecimal amount) {
        if (amount.compareTo(getAvailableBalance()) > 0) {
            throw new IllegalArgumentException("Insufficient available balance to freeze");
        }
        this.frozenBalance = this.frozenBalance.add(amount);
    }

    public void unfreeze(BigDecimal amount) {
        this.frozenBalance = this.frozenBalance.subtract(amount).max(BigDecimal.ZERO);
    }
}
