package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class SlaPolicyInvalidException extends ApiException {
    public SlaPolicyInvalidException() {
        super(ErrorCode.SLA_POLICY_INVALID, "error.sla.policy-invalid");
    }
}
