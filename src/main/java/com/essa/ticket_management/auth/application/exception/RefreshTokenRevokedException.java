package com.essa.ticket_management.auth.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class RefreshTokenRevokedException extends ApiException {

    public RefreshTokenRevokedException() {
        super(
                ErrorCode.REFRESH_TOKEN_REVOKED,
                "error.auth.refresh-token-revoked"
        );
    }
}