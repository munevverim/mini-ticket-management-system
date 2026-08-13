package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.*;
public class TicketOperationForbiddenException extends ApiException {
    public TicketOperationForbiddenException(Long id) { super(ErrorCode.TICKET_OPERATION_FORBIDDEN, "error.ticket.operation-forbidden", id); }
}
