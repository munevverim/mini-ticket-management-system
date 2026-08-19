package com.essa.ticket_management.shared.idempotency;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class IdempotencyConflictException extends ApiException {
    public IdempotencyConflictException() {
        super(ErrorCode.IDEMPOTENCY_CONFLICT, "idempotency.conflict");
    }
}
