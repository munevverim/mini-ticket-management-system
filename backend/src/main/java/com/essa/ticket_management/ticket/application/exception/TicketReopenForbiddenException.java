package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class TicketReopenForbiddenException extends ApiException {
    public TicketReopenForbiddenException(Long ticketId) {
        super(ErrorCode.TICKET_REOPEN_FORBIDDEN, "error.ticket.reopen-forbidden", ticketId);
    }
}
