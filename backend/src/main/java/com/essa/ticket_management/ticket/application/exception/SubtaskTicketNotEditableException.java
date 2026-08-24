package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;
import com.essa.ticket_management.ticket.domain.TicketStatus;

public class SubtaskTicketNotEditableException extends ApiException {
    public SubtaskTicketNotEditableException(Long ticketId, TicketStatus currentStatus) {
        super(ErrorCode.SUBTASK_TICKET_NOT_EDITABLE,
                "error.subtask.ticket-not-editable", ticketId, currentStatus);
    }
}
