package com.essa.ticket_management.auth.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class TokenRevocationUnavailableException extends ApiException {
    public TokenRevocationUnavailableException() {
        super(ErrorCode.TOKEN_REVOCATION_UNAVAILABLE, "error.auth.token-revocation-unavailable");
    }
}
