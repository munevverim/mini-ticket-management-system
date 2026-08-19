package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class InvalidTicketCategoryException extends ApiException {
    public InvalidTicketCategoryException(Long categoryId) {
        super(ErrorCode.TICKET_CATEGORY_INVALID, "error.ticket.category-invalid", categoryId);
    }
}
