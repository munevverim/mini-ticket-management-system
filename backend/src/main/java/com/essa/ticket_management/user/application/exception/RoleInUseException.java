package com.essa.ticket_management.user.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class RoleInUseException extends ApiException {
    public RoleInUseException() {
        super(ErrorCode.ROLE_IN_USE, "error.role.in-use");
    }
}
