package com.essa.ticket_management.user.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class UserRoleChangeForbiddenException extends ApiException {
    public UserRoleChangeForbiddenException() {
        super(ErrorCode.FORBIDDEN, "error.user.role-change-forbidden");
    }
}
