package com.essa.ticket_management.automation.api.dto;

import com.essa.ticket_management.automation.application.action.ActionSpec;
import com.essa.ticket_management.automation.application.condition.ConditionNode;
import com.essa.ticket_management.automation.domain.AutomationTriggerType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AutomationRuleResponse(
        Long id, String name, String description, AutomationTriggerType triggerType,
        ConditionNode conditions, List<ActionSpec> actions,
        boolean enabled, int priority,
        UUID createdById, String createdByName,
        Instant createdAt, Instant updatedAt
) {}
