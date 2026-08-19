package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class TicketHasIncompleteSubtasksException extends ApiException {
    public TicketHasIncompleteSubtasksException(Long ticketId) {
        super(ErrorCode.TICKET_HAS_INCOMPLETE_SUBTASKS, "error.ticket.incomplete-subtasks", ticketId);
    }
}
