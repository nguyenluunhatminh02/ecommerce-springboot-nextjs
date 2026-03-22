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
public class SubscriptionResponse {
    private Long id;
    private UUID userId;
    private String userName;
    private String userEmail;
    private Long planId;
    private String planName;
    private String status; // ACTIVE, PAUSED, CANCELLED, EXPIRED, PAST_DUE
    private BigDecimal price;
    private String billingInterval;
    private Integer quantity;
    private LocalDateTime currentPeriodStart;
    private LocalDateTime currentPeriodEnd;
    private LocalDateTime nextBillingDate;
    private Boolean autoRenew;
    private Integer trialDaysRemaining;
    private Boolean isInTrial;
    private BigDecimal totalPaid;
    private Integer totalInvoices;
    private Integer paidInvoices;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
    private LocalDateTime pausedAt;
    private List<SubscriptionInvoiceResponse> recentInvoices;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SubscriptionInvoiceResponse {
        private Long id;
        private String invoiceNumber;
        private BigDecimal amount;
        private BigDecimal taxAmount;
        private BigDecimal totalAmount;
        private String status; // PAID, PENDING, OVERDUE, CANCELLED
        private LocalDateTime dueDate;
        private LocalDateTime paidAt;
        private String paymentMethod;
        private String billingPeriod;
    }
}
