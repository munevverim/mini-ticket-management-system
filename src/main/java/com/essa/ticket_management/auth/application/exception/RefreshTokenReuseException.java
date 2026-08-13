package com.essa.ticket_management.auth.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class RefreshTokenReuseException extends ApiException {

    public RefreshTokenReuseException() {
        super(
                ErrorCode.REFRESH_TOKEN_REUSE,
                "error.auth.refresh-token-reuse"
        );
    }
}