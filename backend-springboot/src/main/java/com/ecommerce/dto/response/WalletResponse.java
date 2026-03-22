package com.ecommerce.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletResponse {
    private Long id;
    private UUID userId;
    private String userName;
    private BigDecimal balance;
    private BigDecimal frozenBalance;
    private BigDecimal availableBalance;
    private String currency;
    private Boolean isActive;
    private BigDecimal totalDeposited;
    private BigDecimal totalWithdrawn;
    private BigDecimal totalSpent;
    private BigDecimal totalEarned;
    private Integer totalTransactions;
    private List<WalletTransactionResponse> recentTransactions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WalletTransactionResponse {
        private Long id;
        private String transactionType; // DEPOSIT, WITHDRAWAL, PURCHASE, REFUND, TRANSFER_IN, TRANSFER_OUT, EARNING, CASHBACK
        private BigDecimal amount;
        private BigDecimal balanceBefore;
        private BigDecimal balanceAfter;
        private String status; // COMPLETED, PENDING, FAILED, CANCELLED
        private String description;
        private String referenceType;
        private String referenceId;
        private String paymentMethod;
        private LocalDateTime createdAt;
    }
}
