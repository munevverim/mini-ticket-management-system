package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;
import com.essa.ticket_management.ticket.domain.TicketStatus;

public class SubtaskRequiresTicketInProgressException extends ApiException {
    public SubtaskRequiresTicketInProgressException(Long ticketId, TicketStatus currentStatus) {
        super(ErrorCode.SUBTASK_REQUIRES_TICKET_IN_PROGRESS,
                "error.subtask.ticket-in-progress-required", ticketId, currentStatus);
    }
}
