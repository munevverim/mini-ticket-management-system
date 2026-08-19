package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class SubtaskNotFoundException extends ApiException {
    public SubtaskNotFoundException(Long id) {
        super(ErrorCode.SUBTASK_NOT_FOUND, "error.subtask.not-found", id);
    }
}
