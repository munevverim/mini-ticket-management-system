package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.*;
public class TicketAssignmentRequiredException extends ApiException {
    public TicketAssignmentRequiredException(Long id) { super(ErrorCode.TICKET_ASSIGNMENT_REQUIRED, "error.ticket.assignment-required", id); }
}
