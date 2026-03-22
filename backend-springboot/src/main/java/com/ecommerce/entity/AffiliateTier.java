package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "affiliate_tiers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AffiliateTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "affiliate_program_id", nullable = false)
    private AffiliateProgram affiliateProgram;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private BigDecimal commissionRate;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal minimumSalesAmount = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private Integer minimumConversions = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer sortOrder = 0;

    @Column(columnDefinition = "TEXT")
    private String benefits;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
