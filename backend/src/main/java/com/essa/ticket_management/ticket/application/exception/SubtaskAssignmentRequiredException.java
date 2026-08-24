package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class SubtaskAssignmentRequiredException extends ApiException {
    public SubtaskAssignmentRequiredException(Long subtaskId) {
        super(ErrorCode.SUBTASK_ASSIGNMENT_REQUIRED, "error.subtask.assignment-required", subtaskId);
    }
}
