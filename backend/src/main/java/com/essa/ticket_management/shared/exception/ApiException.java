package com.essa.ticket_management.shared.exception;

import lombok.Getter;

@Getter
public abstract class ApiException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String messageKey;
    private final Object[] messageArgs;

    protected ApiException(
            ErrorCode errorCode,
            String messageKey,
            Object... messageArgs
    ) {
        this.errorCode = errorCode;
        this.messageKey = messageKey;
        this.messageArgs = messageArgs;
    }
}