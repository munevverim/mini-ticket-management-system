package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.*;
import com.essa.ticket_management.ticket.domain.TicketStatus;
public class InvalidTicketStatusTransitionException extends ApiException {
    public InvalidTicketStatusTransitionException(TicketStatus from, TicketStatus to) {
        super(ErrorCode.TICKET_INVALID_STATUS_TRANSITION, "error.ticket.invalid-status-transition", from, to);
    }
}
