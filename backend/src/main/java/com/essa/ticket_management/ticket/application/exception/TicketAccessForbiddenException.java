package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class TicketAccessForbiddenException extends ApiException {
    public TicketAccessForbiddenException(Long id) { super(ErrorCode.FORBIDDEN, "error.ticket.access-forbidden", id); }
}
