package com.essa.ticket_management.user.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class DefaultRoleNotConfiguredException extends ApiException {
    public DefaultRoleNotConfiguredException() {
        super(ErrorCode.DEFAULT_ROLE_NOT_CONFIGURED, "error.role.default-not-configured");
    }
}
