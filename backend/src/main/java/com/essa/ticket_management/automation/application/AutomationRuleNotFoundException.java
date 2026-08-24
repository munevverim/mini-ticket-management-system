package com.essa.ticket_management.automation.application;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class AutomationRuleNotFoundException extends ApiException {
    public AutomationRuleNotFoundException(Long id) {
        super(ErrorCode.AUTOMATION_RULE_NOT_FOUND, "error.automation.rule-not-found", id);
    }
}
