package com.ecommerce.repository;

import com.ecommerce.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

    List<OutboxEvent> findByStatusOrderByCreatedAtAsc(String status);

    @Query("SELECT o FROM OutboxEvent o WHERE o.status = 'PENDING' AND o.retryCount < o.maxRetries ORDER BY o.createdAt ASC")
    List<OutboxEvent> findPendingEvents();

    @Modifying
    @Query("UPDATE OutboxEvent o SET o.status = 'PROCESSED', o.processedAt = :processedAt WHERE o.id = :id")
    void markAsProcessed(UUID id, LocalDateTime processedAt);

    @Modifying
    @Query("UPDATE OutboxEvent o SET o.status = 'FAILED', o.errorMessage = :error, o.retryCount = o.retryCount + 1 WHERE o.id = :id")
    void markAsFailed(UUID id, String error);

    @Modifying
    @Query("DELETE FROM OutboxEvent o WHERE o.status = 'PROCESSED' AND o.processedAt < :before")
    void deleteProcessedBefore(LocalDateTime before);
}
