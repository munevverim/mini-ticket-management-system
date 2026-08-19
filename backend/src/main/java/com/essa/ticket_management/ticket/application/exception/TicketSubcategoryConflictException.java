package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class TicketSubcategoryConflictException extends ApiException {
    public TicketSubcategoryConflictException(Long categoryId) {
        super(ErrorCode.TICKET_SUBCATEGORY_CONFLICT, "error.ticket.subcategory-conflict", categoryId);
    }
}
