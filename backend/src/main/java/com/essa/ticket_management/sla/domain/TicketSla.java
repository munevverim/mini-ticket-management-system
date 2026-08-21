package com.essa.ticket_management.sla.domain;

import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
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
    @Column(name = "current_cycle", nullable = false)
    private int currentCycle;
    @Column(name = "started_at", nullable = false)
    private Instant startedAt;
    @Column(name = "response_due_at", nullable = false)
    private Instant responseDueAt;
    @Column(name = "resolution_due_at", nullable = false)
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

    @Column(name = "response_warning_sent_at")
    private Instant responseWarningSentAt;
    @Column(name = "response_breach_notified_at")
    private Instant responseBreachNotifiedAt;
    @Column(name = "resolution_warning_sent_at")
    private Instant resolutionWarningSentAt;
    @Column(name = "resolution_critical_sent_at")
    private Instant resolutionCriticalSentAt;
    @Column(name = "resolution_breach_notified_at")
    private Instant resolutionBreachNotifiedAt;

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
        this.currentCycle = 1;
        this.responseDueAt = BusinessCalendarClock.addBusinessDuration(startedAt, Duration.ofSeconds(responseTargetSeconds), policy.getCalendar());
        this.resolutionDueAt = BusinessCalendarClock.addBusinessDuration(startedAt, Duration.ofSeconds(resolutionTargetSeconds), policy.getCalendar());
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

    public void startNewCycle(Instant occurredAt) {
        currentCycle++;
        startedAt = occurredAt;
        responseDueAt = BusinessCalendarClock.addBusinessDuration(occurredAt, Duration.ofSeconds(responseTargetSeconds), policy.getCalendar());
        resolutionDueAt = BusinessCalendarClock.addBusinessDuration(occurredAt, Duration.ofSeconds(resolutionTargetSeconds), policy.getCalendar());
        firstResponseAt = null;
        firstRespondedBy = null;
        responseState = SlaState.PENDING;
        resolvedAt = null;
        resolvedBy = null;
        resolutionState = SlaState.PENDING;
        responseWarningSentAt = null;
        responseBreachNotifiedAt = null;
        resolutionWarningSentAt = null;
        resolutionCriticalSentAt = null;
        resolutionBreachNotifiedAt = null;
        closedAt = null;
        closedBy = null;
    }

    public boolean responseWarningDue(Instant now, double warningRatio) {
        return firstResponseAt == null && responseWarningSentAt == null
                && !now.isBefore(BusinessCalendarClock.addBusinessDuration(startedAt,
                        Duration.ofSeconds((long) (responseTargetSeconds * warningRatio)), policy.getCalendar()));
    }

    public boolean resolutionWarningDue(Instant now, double warningRatio) {
        return resolvedAt == null && resolutionWarningSentAt == null
                && !now.isBefore(BusinessCalendarClock.addBusinessDuration(startedAt,
                        Duration.ofSeconds((long) (resolutionTargetSeconds * warningRatio)), policy.getCalendar()));
    }

    public boolean resolutionCriticalDue(Instant now, double criticalRatio) {
        return resolvedAt == null && resolutionCriticalSentAt == null
                && !now.isBefore(BusinessCalendarClock.addBusinessDuration(startedAt,
                        Duration.ofSeconds((long) (resolutionTargetSeconds * criticalRatio)), policy.getCalendar()))
                && now.isBefore(resolutionDueAt);
    }

    public boolean markResponseBreached(Instant now) {
        if (firstResponseAt != null || now.isBefore(responseDueAt)) return false;
        responseState = SlaState.BREACHED;
        if (responseWarningSentAt == null) responseWarningSentAt = now;
        if (responseBreachNotifiedAt != null) return false;
        responseBreachNotifiedAt = now;
        return true;
    }

    public boolean markResolutionBreached(Instant now) {
        if (resolvedAt != null || now.isBefore(resolutionDueAt)) return false;
        resolutionState = SlaState.BREACHED;
        if (resolutionWarningSentAt == null) resolutionWarningSentAt = now;
        if (resolutionCriticalSentAt == null) resolutionCriticalSentAt = now;
        if (resolutionBreachNotifiedAt != null) return false;
        resolutionBreachNotifiedAt = now;
        return true;
    }

    public void markResponseWarningSent(Instant now) { responseWarningSentAt = now; }
    public void markResolutionWarningSent(Instant now) { resolutionWarningSentAt = now; }
    public void markResolutionCriticalSent(Instant now) {
        if (resolutionWarningSentAt == null) resolutionWarningSentAt = now;
        resolutionCriticalSentAt = now;
    }
}
