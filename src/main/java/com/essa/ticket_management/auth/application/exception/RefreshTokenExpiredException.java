package com.essa.ticket_management.auth.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class RefreshTokenExpiredException extends ApiException {

    public RefreshTokenExpiredException() {
        super(
                ErrorCode.REFRESH_TOKEN_EXPIRED,
                "error.auth.refresh-token-expired"
        );
    }
}
