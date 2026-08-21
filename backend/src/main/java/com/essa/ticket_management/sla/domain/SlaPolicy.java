package com.essa.ticket_management.sla.domain;

import com.essa.ticket_management.ticket.domain.TicketPriority;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.Instant;

@Entity
@Table(name = "sla_policies")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SlaPolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketPriority priority;

    @Column(nullable = false)
    private int version;

    @Column(name = "response_target_seconds", nullable = false)
    private long responseTargetSeconds;

    @Column(name = "resolution_target_seconds", nullable = false)
    private long resolutionTargetSeconds;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "effective_from", nullable = false)
    private Instant effectiveFrom;

    @Column(name = "effective_to")
    private Instant effectiveTo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "calendar_id")
    private BusinessCalendar calendar;

    public SlaPolicy(String name, TicketPriority priority, int version, long responseTargetSeconds,
                      long resolutionTargetSeconds, Instant effectiveFrom, BusinessCalendar calendar) {
        this.name = name;
        this.priority = priority;
        this.version = version;
        this.responseTargetSeconds = responseTargetSeconds;
        this.resolutionTargetSeconds = resolutionTargetSeconds;
        this.active = true;
        this.effectiveFrom = effectiveFrom;
        this.calendar = calendar;
    }

    public void close(Instant at) {
        this.active = false;
        this.effectiveTo = at;
    }

    public Duration responseTarget() { return Duration.ofSeconds(responseTargetSeconds); }
    public Duration resolutionTarget() { return Duration.ofSeconds(resolutionTargetSeconds); }
}
