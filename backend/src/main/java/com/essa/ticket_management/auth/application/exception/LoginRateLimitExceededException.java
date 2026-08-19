package com.essa.ticket_management.auth.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;
import lombok.Getter;

@Getter
public class LoginRateLimitExceededException extends ApiException {
    private final long retryAfterSeconds;

    public LoginRateLimitExceededException(long retryAfterSeconds) {
        super(ErrorCode.LOGIN_RATE_LIMIT_EXCEEDED, "error.auth.login-rate-limit");
        this.retryAfterSeconds = Math.max(1, retryAfterSeconds);
    }
}
