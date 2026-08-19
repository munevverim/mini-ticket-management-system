package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;
import com.essa.ticket_management.ticket.domain.SubtaskStatus;

public class InvalidSubtaskStatusTransitionException extends ApiException {
    public InvalidSubtaskStatusTransitionException(Long subtaskId, SubtaskStatus from, SubtaskStatus to) {
        super(ErrorCode.SUBTASK_INVALID_STATUS_TRANSITION,
                "error.subtask.invalid-status-transition", subtaskId, from, to);
    }
}
