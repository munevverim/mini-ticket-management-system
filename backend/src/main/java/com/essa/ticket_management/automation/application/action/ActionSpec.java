package com.essa.ticket_management.automation.application.action;

import java.util.Map;

/**
 * One step of a rule's action list, e.g. {@code {"type": "ASSIGN_BY_ROLE", "params": {"roleId": "3"}}}.
 * Params are kept as raw strings (rather than a typed field per action) so new action types don't
 * require a schema migration — each {@link AutomationAction} defines and validates its own keys.
 */
public record ActionSpec(ActionType type, Map<String, String> params) {
    public String param(String key) {
        return params == null ? null : params.get(key);
    }

    public String requireParam(String key) {
        String value = param(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Action " + type + " is missing required param '" + key + "'");
        }
        return value;
    }
}
