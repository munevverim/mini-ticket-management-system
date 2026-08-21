package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class BusinessCalendarHoursInvalidException extends ApiException {
    public BusinessCalendarHoursInvalidException() {
        super(ErrorCode.BUSINESS_CALENDAR_HOURS_INVALID, "error.sla.calendar-hours-invalid");
    }
}
