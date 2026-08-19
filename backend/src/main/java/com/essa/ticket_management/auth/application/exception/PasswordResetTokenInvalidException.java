package com.essa.ticket_management.auth.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class PasswordResetTokenInvalidException extends ApiException {
    public PasswordResetTokenInvalidException() {
        super(ErrorCode.PASSWORD_RESET_TOKEN_INVALID, "error.auth.password-reset-token-invalid");
    }
}
