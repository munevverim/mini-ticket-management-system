package com.essa.ticket_management.automation.api.dto;

import com.essa.ticket_management.automation.application.action.ActionSpec;
import com.essa.ticket_management.automation.application.condition.ConditionNode;
import com.essa.ticket_management.automation.domain.AutomationTriggerType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateAutomationRuleRequest(
        @NotEmpty @Size(max = 150) String name,
        @Size(max = 500) String description,
        @NotNull AutomationTriggerType triggerType,
        @NotNull @Valid ConditionNode conditions,
        @NotEmpty @Valid List<ActionSpec> actions,
        int priority
) {}
