package com.essa.ticket_management.automation.application.condition;

import com.essa.ticket_management.automation.domain.ConditionOperator;

import java.util.List;

/**
 * A node in the condition tree stored on {@code AutomationRule.conditions}. Exactly one of
 * {@code all}/{@code any} (a composite) or {@code field} (a leaf comparison) is set per node:
 * <pre>{@code {"all": [{"field": "priority", "op": "EQUALS", "value": "CRITICAL"}]}}</pre>
 */
public record ConditionNode(
        List<ConditionNode> all,
        List<ConditionNode> any,
        String field,
        ConditionOperator op,
        String value
) {}
