package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "email_campaigns")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailCampaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String subject;

    private String previewText;

    private String fromName;

    private String fromEmail;

    private String replyToEmail;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String htmlContent;

    @Column(columnDefinition = "TEXT")
    private String textContent;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CampaignStatus status = CampaignStatus.DRAFT;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CampaignType type = CampaignType.REGULAR;

    private String segment; // JSON - audience targeting rules

    @Column(nullable = false)
    @Builder.Default
    private Integer totalRecipients = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer sentCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer deliveredCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer openCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer clickCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer bounceCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer unsubscribeCount = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer complaintCount = 0;

    private LocalDateTime scheduledAt;

    private LocalDateTime sentAt;

    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id")
    private Shop shop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private EmailTemplate template;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Double getOpenRate() {
        if (deliveredCount == 0) return 0.0;
        return (double) openCount / deliveredCount * 100;
    }

    public Double getClickRate() {
        if (deliveredCount == 0) return 0.0;
        return (double) clickCount / deliveredCount * 100;
    }

    public Double getBounceRate() {
        if (sentCount == 0) return 0.0;
        return (double) bounceCount / sentCount * 100;
    }

    public Double getUnsubscribeRate() {
        if (deliveredCount == 0) return 0.0;
        return (double) unsubscribeCount / deliveredCount * 100;
    }

    public enum CampaignStatus {
        DRAFT, SCHEDULED, SENDING, SENT, PAUSED, CANCELLED, FAILED
    }

    public enum CampaignType {
        REGULAR, AUTOMATED, TRANSACTIONAL, A_B_TEST, RSS
    }
}
