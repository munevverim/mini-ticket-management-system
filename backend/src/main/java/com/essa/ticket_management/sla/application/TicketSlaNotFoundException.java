package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class TicketSlaNotFoundException extends ApiException {
    public TicketSlaNotFoundException(Long ticketId) {
        super(ErrorCode.TICKET_SLA_NOT_FOUND, "error.sla.ticket-not-found", ticketId);
    }
}
