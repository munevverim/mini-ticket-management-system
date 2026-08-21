package com.essa.ticket_management.user.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class RoleNotFoundException extends ApiException {
    public RoleNotFoundException(Long id) {
        super(ErrorCode.ROLE_NOT_FOUND, "error.role.not-found", id);
    }
}
