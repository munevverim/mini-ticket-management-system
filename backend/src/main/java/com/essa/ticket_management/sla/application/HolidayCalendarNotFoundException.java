package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class HolidayCalendarNotFoundException extends ApiException {
    public HolidayCalendarNotFoundException(Long id) {
        super(ErrorCode.HOLIDAY_CALENDAR_NOT_FOUND, "error.sla.holiday-calendar-not-found", id);
    }
}
