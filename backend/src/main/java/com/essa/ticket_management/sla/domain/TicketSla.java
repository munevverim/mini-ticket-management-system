package com.essa.ticket_management.sla.domain;

import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "ticket_slas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketSla {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false, unique = true)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false)
    private SlaPolicy policy;

    @Column(name = "policy_version", nullable = false, updatable = false)
    private int policyVersion;
    @Column(name = "response_target_seconds", nullable = false, updatable = false)
    private long responseTargetSeconds;
    @Column(name = "resolution_target_seconds", nullable = false, updatable = false)
    private long resolutionTargetSeconds;
    @Column(name = "started_at", nullable = false, updatable = false)
    private Instant startedAt;
    @Column(name = "response_due_at", nullable = false, updatable = false)
    private Instant responseDueAt;
    @Column(name = "resolution_due_at", nullable = false, updatable = false)
    private Instant resolutionDueAt;

    @Column(name = "first_response_at")
    private Instant firstResponseAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "first_responded_by")
    private User firstRespondedBy;
    @Enumerated(EnumType.STRING)
    @Column(name = "response_state", nullable = false, length = 20)
    private SlaState responseState;

    @Column(name = "resolved_at")
    private Instant resolvedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by")
    private User resolvedBy;
    @Enumerated(EnumType.STRING)
    @Column(name = "resolution_state", nullable = false, length = 20)
    private SlaState resolutionState;

    @Column(name = "closed_at")
    private Instant closedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "closed_by")
    private User closedBy;

    public TicketSla(Ticket ticket, SlaPolicy policy, Instant startedAt) {
        this.ticket = ticket;
        this.policy = policy;
        this.policyVersion = policy.getVersion();
        this.responseTargetSeconds = policy.getResponseTargetSeconds();
        this.resolutionTargetSeconds = policy.getResolutionTargetSeconds();
        this.startedAt = startedAt;
        this.responseDueAt = startedAt.plusSeconds(responseTargetSeconds);
        this.resolutionDueAt = startedAt.plusSeconds(resolutionTargetSeconds);
        this.responseState = SlaState.PENDING;
        this.resolutionState = SlaState.PENDING;
    }

    public void recordFirstResponse(Instant occurredAt, User actor) {
        if (firstResponseAt != null) return;
        firstResponseAt = occurredAt;
        firstRespondedBy = actor;
        responseState = occurredAt.isAfter(responseDueAt) ? SlaState.BREACHED : SlaState.MET;
    }

    public void recordResolution(Instant occurredAt, User actor) {
        if (resolvedAt != null) return;
        resolvedAt = occurredAt;
        resolvedBy = actor;
        resolutionState = occurredAt.isAfter(resolutionDueAt) ? SlaState.BREACHED : SlaState.MET;
    }

    public void recordClosure(Instant occurredAt, User actor) {
        if (closedAt != null) return;
        closedAt = occurredAt;
        closedBy = actor;
    }
}
