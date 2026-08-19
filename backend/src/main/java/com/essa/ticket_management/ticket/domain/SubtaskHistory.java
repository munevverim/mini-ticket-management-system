package com.essa.ticket_management.ticket.domain;

import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "subtask_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SubtaskHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subtask_id")
    private Subtask subtask;
    @Column(name = "subtask_reference", nullable = false)
    private Long subtaskReference;
    @Column(name = "subtask_title", nullable = false, length = 200)
    private String subtaskTitle;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    private User actor;
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 40)
    private SubtaskHistoryEventType eventType;
    @Column(name = "old_value", length = 1000)
    private String oldValue;
    @Column(name = "new_value", length = 1000)
    private String newValue;
    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    public SubtaskHistory(Subtask subtask, User actor, SubtaskHistoryEventType eventType,
                          String oldValue, String newValue, Instant occurredAt) {
        this.subtask = subtask;
        this.subtaskReference = subtask.getId();
        this.subtaskTitle = subtask.getTitle();
        this.ticket = subtask.getTicket();
        this.actor = actor;
        this.eventType = eventType;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.occurredAt = occurredAt;
    }
}
