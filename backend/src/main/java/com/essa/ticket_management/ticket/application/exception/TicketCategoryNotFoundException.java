package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class TicketCategoryNotFoundException extends ApiException {
    public TicketCategoryNotFoundException(Long categoryId) {
        super(ErrorCode.TICKET_CATEGORY_NOT_FOUND, "error.ticket.category-not-found", categoryId);
    }
}
