package com.essa.ticket_management.automation.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Records that a ticket-lifecycle action happened, for {@code AutomationEventProcessor} to pick up
 * later in its own transaction. Mirrors {@link com.essa.ticket_management.outbox.domain.OutboxEvent}'s
 * shape and unprocessed-row polling pattern, but drives rule evaluation instead of message delivery.
 */
@Entity
@Table(name = "automation_events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AutomationEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "aggregate_type", nullable = false)
    private String aggregateType;
    @Column(name = "aggregate_id", nullable = false)
    private Long aggregateId;
    @Enumerated(EnumType.STRING)
    @Column(name = "trigger_type", nullable = false, length = 40)
    private AutomationTriggerType triggerType;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "processed_at")
    private Instant processedAt;

    public AutomationEvent(String aggregateType, Long aggregateId, AutomationTriggerType triggerType, String payload) {
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.triggerType = triggerType;
        this.payload = payload;
        this.createdAt = Instant.now();
    }

    public void markProcessed() { processedAt = Instant.now(); }
}
