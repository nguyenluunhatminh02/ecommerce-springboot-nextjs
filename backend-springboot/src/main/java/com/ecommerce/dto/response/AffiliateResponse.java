package com.ecommerce.dto.response;

import java.util.UUID;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AffiliateResponse {
    private Long id;
    private UUID userId;
    private String userName;
    private String userEmail;
    private Long programId;
    private String programName;
    private String affiliateCode;
    private String referralLink;
    private String status; // PENDING, APPROVED, REJECTED, SUSPENDED
    private String currentTier;
    private BigDecimal commissionRate;
    private BigDecimal totalEarnings;
    private BigDecimal pendingEarnings;
    private BigDecimal paidEarnings;
    private BigDecimal availableBalance;
    private Integer totalReferrals;
    private Integer totalConversions;
    private BigDecimal conversionRate;
    private BigDecimal totalRevenue;
    private Integer totalClicks;
    private String paymentMethod;
    private String paymentDetails;
    private LocalDateTime lastPayoutDate;
    private BigDecimal lastPayoutAmount;
    private LocalDateTime approvedAt;
    private LocalDateTime joinedAt;
    private LocalDateTime lastActivityAt;
}
