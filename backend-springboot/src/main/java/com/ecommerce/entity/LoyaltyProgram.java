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
@Table(name = "loyalty_programs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoyaltyProgram {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal pointsPerDollar = BigDecimal.ONE; // how many points per dollar spent

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal dollarsPerPoint = new BigDecimal("0.01"); // redemption rate

    @Column(nullable = false)
    @Builder.Default
    private Integer minimumRedemptionPoints = 100;

    @Column(nullable = false)
    @Builder.Default
    private Integer pointsExpirationDays = 365;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal signupBonusPoints = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal referralBonusPoints = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal birthdayBonusPoints = BigDecimal.ZERO;

    @JsonIgnore
    @OneToMany(mappedBy = "loyaltyProgram", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LoyaltyTier> tiers = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "loyaltyProgram", cascade = CascadeType.ALL)
    @Builder.Default
    private List<LoyaltyMember> members = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id")
    private Shop shop;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
