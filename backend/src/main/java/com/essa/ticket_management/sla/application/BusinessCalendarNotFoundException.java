package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class BusinessCalendarNotFoundException extends ApiException {
    public BusinessCalendarNotFoundException(Long id) {
        super(ErrorCode.BUSINESS_CALENDAR_NOT_FOUND, "error.sla.calendar-not-found", id);
    }
}
