package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class TicketCategoryConflictException extends ApiException {
    public TicketCategoryConflictException() {
        super(ErrorCode.TICKET_CATEGORY_CONFLICT, "error.ticket.category-conflict");
    }
}
