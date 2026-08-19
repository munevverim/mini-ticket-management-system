package com.essa.ticket_management.ticket.domain;

import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "ticket_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;
    @Column(name = "ticket_reference", nullable = false)
    private Long ticketReference;
    @Column(name = "ticket_title", nullable = false, length = 200)
    private String ticketTitle;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actor_id", nullable = false)
    private User actor;
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private TicketHistoryEventType eventType;
    @Column(name = "old_value", length = 1000)
    private String oldValue;
    @Column(name = "new_value", length = 1000)
    private String newValue;
    @Column(length = 1000)
    private String details;
    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    public TicketHistory(Ticket ticket, User actor, TicketHistoryEventType eventType, String oldValue,
                         String newValue, String details, Instant occurredAt) {
        this.ticket = ticket;
        this.ticketReference = ticket.getId();
        this.ticketTitle = ticket.getTitle();
        this.actor = actor;
        this.eventType = eventType;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.details = details;
        this.occurredAt = occurredAt;
    }
}
