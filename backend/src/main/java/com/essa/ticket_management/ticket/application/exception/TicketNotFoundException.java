package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.*;
public class TicketNotFoundException extends ApiException {
    public TicketNotFoundException(Long id) { super(ErrorCode.TICKET_NOT_FOUND, "error.ticket.not-found", id); }
}
