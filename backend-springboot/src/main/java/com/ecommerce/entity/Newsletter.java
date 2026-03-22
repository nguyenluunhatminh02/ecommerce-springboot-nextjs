package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "newsletters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Newsletter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    private String name;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    private String source; // CHECKOUT, FOOTER, POPUP, LANDING_PAGE, IMPORT

    @Column(columnDefinition = "TEXT")
    private String preferences; // JSON - what categories/topics they're interested in

    private String ipAddress;

    private String confirmationToken;

    private LocalDateTime confirmedAt;

    private LocalDateTime unsubscribedAt;

    private String unsubscribeReason;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isDoubleOptIn = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum SubscriptionStatus {
        PENDING, ACTIVE, UNSUBSCRIBED, BOUNCED, COMPLAINED
    }
}
