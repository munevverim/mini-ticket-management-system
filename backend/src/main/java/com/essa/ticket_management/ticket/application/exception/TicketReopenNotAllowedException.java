package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;
import com.essa.ticket_management.ticket.domain.TicketStatus;

public class TicketReopenNotAllowedException extends ApiException {
    public TicketReopenNotAllowedException(Long ticketId, TicketStatus currentStatus) {
        super(ErrorCode.TICKET_REOPEN_NOT_ALLOWED,
                "error.ticket.reopen-not-allowed", ticketId, currentStatus);
    }
}
