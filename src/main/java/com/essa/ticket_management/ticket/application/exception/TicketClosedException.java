package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.*;
public class TicketClosedException extends ApiException {
    public TicketClosedException(Long id) { super(ErrorCode.TICKET_CLOSED, "error.ticket.closed", id); }
}
