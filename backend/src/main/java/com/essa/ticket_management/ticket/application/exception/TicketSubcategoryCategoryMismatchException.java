package com.essa.ticket_management.ticket.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class TicketSubcategoryCategoryMismatchException extends ApiException {
    public TicketSubcategoryCategoryMismatchException(Long categoryId, Long subcategoryId) {
        super(ErrorCode.TICKET_SUBCATEGORY_CATEGORY_MISMATCH,
                "error.ticket.subcategory-category-mismatch", subcategoryId, categoryId);
    }
}
