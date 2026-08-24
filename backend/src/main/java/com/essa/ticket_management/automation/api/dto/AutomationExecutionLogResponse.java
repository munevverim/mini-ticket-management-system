package com.essa.ticket_management.automation.api.dto;

import com.essa.ticket_management.automation.domain.AutomationExecutionStatus;

import java.time.Instant;

public record AutomationExecutionLogResponse(
        Long id, Long ruleId, Long eventId, boolean matched,
        AutomationExecutionStatus status, String errorMessage, Instant executedAt
) {}
