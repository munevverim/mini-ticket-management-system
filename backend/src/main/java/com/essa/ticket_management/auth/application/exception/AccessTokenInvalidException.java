package com.essa.ticket_management.auth.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class AccessTokenInvalidException extends ApiException {
    public AccessTokenInvalidException() {
        super(ErrorCode.ACCESS_TOKEN_INVALID, "error.auth.access-token-invalid");
    }
}
