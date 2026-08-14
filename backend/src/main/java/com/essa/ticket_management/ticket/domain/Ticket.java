package com.essa.ticket_management.ticket.domain;

import com.essa.ticket_management.shared.persistence.BaseEntity;
import com.essa.ticket_management.ticket.application.exception.*;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "tickets")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket extends BaseEntity {
    @Version
    @Column(nullable = false)
    private Long version;

    @Column(nullable = false, length = 200)
    private String title;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketStatus status;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketPriority priority;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    @Column(name = "first_response_at")
    private Instant firstResponseAt;
    @Column(name = "resolved_at")
    private Instant resolvedAt;
    @Column(name = "closed_at")
    private Instant closedAt;
    @Column(name = "sla_response_due_at", nullable = false, updatable = false)
    private Instant slaResponseDueAt;
    @Column(name = "sla_resolution_due_at", nullable = false, updatable = false)
    private Instant slaResolutionDueAt;

    public Ticket(String title, String description, TicketPriority priority, User createdBy) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.createdBy = createdBy;
        this.status = TicketStatus.OPEN;
        Instant startedAt = Instant.now();
        this.slaResponseDueAt = startedAt.plus(SlaPolicy.firstResponseTarget(priority));
        this.slaResolutionDueAt = startedAt.plus(SlaPolicy.resolutionTarget(priority));
    }

    public void update(String title, String description, TicketPriority priority) {
        ensureEditable();
        this.title = title;
        this.description = description;
        this.priority = priority;
    }

    public void assignTo(User user) { ensureEditable(); this.assignedTo = user; }

    public void changeStatus(TicketStatus target) {
        ensureEditable();
        if (!status.canTransitionTo(target)) throw new InvalidTicketStatusTransitionException(status, target);
        if (assignedTo == null) throw new TicketAssignmentRequiredException(getId());
        Instant transitionedAt = Instant.now();
        if (target == TicketStatus.IN_PROGRESS && firstResponseAt == null) firstResponseAt = transitionedAt;
        if (target == TicketStatus.RESOLVED && resolvedAt == null) resolvedAt = transitionedAt;
        if (target == TicketStatus.CLOSED && closedAt == null) closedAt = transitionedAt;
        status = target;
    }

    public void ensureEditable() {
        if (status == TicketStatus.CLOSED) throw new TicketClosedException(getId());
    }
}
