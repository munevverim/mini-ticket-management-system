package com.essa.ticket_management.user.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class RoleNameConflictException extends ApiException {
    public RoleNameConflictException(String name) {
        super(ErrorCode.ROLE_NAME_CONFLICT, "error.role.name-conflict", name);
    }
}
