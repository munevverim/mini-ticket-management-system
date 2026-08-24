package com.essa.ticket_management.automation.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "automation_execution_logs")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AutomationExecutionLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rule_id", nullable = false)
    private AutomationRule rule;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private AutomationEvent event;

    @Column(nullable = false)
    private boolean matched;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AutomationExecutionStatus status;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "executed_at", nullable = false)
    private Instant executedAt;

    public AutomationExecutionLog(AutomationRule rule, AutomationEvent event, boolean matched,
                                  AutomationExecutionStatus status, String errorMessage) {
        this.rule = rule;
        this.event = event;
        this.matched = matched;
        this.status = status;
        this.errorMessage = errorMessage;
        this.executedAt = Instant.now();
    }
}
