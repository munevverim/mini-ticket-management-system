package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class InvalidTicketSubcategoryException extends ApiException {
    public InvalidTicketSubcategoryException(Long subcategoryId) {
        super(ErrorCode.TICKET_SUBCATEGORY_INVALID, "error.ticket.subcategory-invalid", subcategoryId);
    }
}
