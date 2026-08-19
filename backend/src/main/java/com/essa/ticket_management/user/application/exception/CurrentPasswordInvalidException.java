package com.essa.ticket_management.user.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class CurrentPasswordInvalidException extends ApiException {
    public CurrentPasswordInvalidException() {
        super(ErrorCode.USER_CURRENT_PASSWORD_INVALID, "error.user.current-password-invalid");
    }
}
