package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class SubtaskOperationForbiddenException extends ApiException {
    public SubtaskOperationForbiddenException(Long ticketId) {
        super(ErrorCode.SUBTASK_OPERATION_FORBIDDEN, "error.subtask.operation-forbidden", ticketId);
    }
}
