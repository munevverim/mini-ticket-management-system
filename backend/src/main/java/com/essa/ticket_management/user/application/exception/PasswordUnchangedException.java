package com.essa.ticket_management.user.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class PasswordUnchangedException extends ApiException {
    public PasswordUnchangedException() {
        super(ErrorCode.USER_PASSWORD_UNCHANGED, "error.user.password-unchanged");
    }
}
