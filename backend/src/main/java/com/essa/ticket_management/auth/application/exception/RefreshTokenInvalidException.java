package com.essa.ticket_management.auth.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class RefreshTokenInvalidException extends ApiException {

    public RefreshTokenInvalidException() {
        super(
                ErrorCode.REFRESH_TOKEN_INVALID,
                "error.auth.refresh-token-invalid"
        );
    }
}
