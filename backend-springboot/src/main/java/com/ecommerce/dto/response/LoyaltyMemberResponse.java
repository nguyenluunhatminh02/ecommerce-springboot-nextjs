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
public class LoyaltyMemberResponse {
    private Long id;
    private UUID userId;
    private String userName;
    private String userEmail;
    private Long programId;
    private String programName;
    private Integer currentPoints;
    private Integer totalPointsEarned;
    private Integer totalPointsRedeemed;
    private Integer totalPointsExpired;
    private String currentTier;
    private String nextTier;
    private Integer pointsToNextTier;
    private BigDecimal lifetimeValue;
    private Integer totalOrders;
    private String referralCode;
    private Integer referralCount;
    private LocalDateTime lastActivityAt;
    private LocalDateTime joinedAt;
    private LocalDateTime pointsExpiryDate;
    private Integer expiringPoints;
}
