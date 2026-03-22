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
public class GiftCardResponse {
    private Long id;
    private String code;
    private BigDecimal initialBalance;
    private BigDecimal currentBalance;
    private String currency;
    private String status; // ACTIVE, USED, EXPIRED, DISABLED
    private Boolean isActive;
    private LocalDateTime expiresAt;
    private String recipientName;
    private String recipientEmail;
    private String senderName;
    private String senderEmail;
    private String personalMessage;
    private String templateDesign;
    private Long purchasedByUserId;
    private String purchasedByUserName;
    private Long redeemedByUserId;
    private String redeemedByUserName;
    private LocalDateTime redeemedAt;
    private LocalDateTime deliveredAt;
    private List<GiftCardTransactionResponse> transactions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GiftCardTransactionResponse {
        private Long id;
        private String transactionType; // PURCHASE, REDEMPTION, REFUND, ADJUSTMENT
        private BigDecimal amount;
        private BigDecimal balanceAfter;
        private UUID orderId;
        private String description;
        private LocalDateTime createdAt;
    }
}
