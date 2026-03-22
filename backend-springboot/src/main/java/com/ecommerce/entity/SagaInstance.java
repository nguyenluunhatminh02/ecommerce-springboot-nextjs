package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Saga instance entity - tracks the state of a long-running distributed transaction.
 * Each saga goes through multiple steps (e.g., reserve inventory → process payment → confirm order).
 */
@Entity
@Table(name = "saga_instances", indexes = {
    @Index(name = "idx_saga_type", columnList = "saga_type"),
    @Index(name = "idx_saga_status", columnList = "status"),
    @Index(name = "idx_saga_correlation", columnList = "correlation_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SagaInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "saga_type", nullable = false, length = 100)
    private String sagaType;

    @Column(name = "correlation_id", nullable = false, length = 100)
    private String correlationId;

    @Column(name = "current_step", nullable = false, length = 100)
    private String currentStep;

    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private String status = "STARTED";

    @Column(name = "payload", columnDefinition = "TEXT")
    private String payload;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @OneToMany(mappedBy = "sagaInstance", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SagaStepLog> stepLogs = new ArrayList<>();

    @Column(name = "started_at", nullable = false, updatable = false)
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {
        if (startedAt == null) startedAt = LocalDateTime.now();
    }

    public void addStepLog(SagaStepLog stepLog) {
        stepLogs.add(stepLog);
        stepLog.setSagaInstance(this);
    }
}
