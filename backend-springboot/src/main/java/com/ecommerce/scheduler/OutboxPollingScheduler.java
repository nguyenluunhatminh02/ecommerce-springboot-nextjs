package com.ecommerce.scheduler;

import com.ecommerce.entity.OutboxEvent;
import com.ecommerce.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Outbox Polling Publisher - Periodically polls the outbox_events table
 * and publishes pending events to Kafka topics.
 * This implements the Transactional Outbox pattern to ensure
 * at-least-once delivery of domain events.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnBean(KafkaTemplate.class)
public class OutboxPollingScheduler {

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay = 5000) // Poll every 5 seconds
    @Transactional
    public void pollAndPublish() {
        List<OutboxEvent> pendingEvents = outboxEventRepository.findPendingEvents();
        if (pendingEvents.isEmpty()) return;

        log.debug("Processing {} outbox events", pendingEvents.size());

        for (OutboxEvent event : pendingEvents) {
            try {
                kafkaTemplate.send(event.getTopic(), event.getAggregateId(), event.getPayload()).get();
                log.info("Outbox event published: id={}, topic={}, key={}",
                        event.getId(), event.getTopic(), event.getAggregateId());
                outboxEventRepository.markAsProcessed(event.getId(), LocalDateTime.now());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Outbox publish interrupted for event {}: {}", event.getId(), e.getMessage());
                outboxEventRepository.markAsFailed(event.getId(), e.getMessage());
            } catch (ExecutionException e) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                log.error("Failed to publish outbox event {}: {}", event.getId(), cause.getMessage());
                outboxEventRepository.markAsFailed(event.getId(), cause.getMessage());
            } catch (Exception e) {
                log.error("Error processing outbox event {}: {}", event.getId(), e.getMessage());
                outboxEventRepository.markAsFailed(event.getId(), e.getMessage());
            }
        }
    }

    // Cleanup old processed events every hour
    @Scheduled(fixedDelay = 3600000)
    @Transactional
    public void cleanupProcessedEvents() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
        outboxEventRepository.deleteProcessedBefore(cutoff);
        log.info("Cleaned up outbox events processed before {}", cutoff);
    }
}
