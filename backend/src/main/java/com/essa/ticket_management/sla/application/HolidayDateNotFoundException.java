package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class HolidayDateNotFoundException extends ApiException {
    public HolidayDateNotFoundException(Long id) {
        super(ErrorCode.HOLIDAY_DATE_NOT_FOUND, "error.sla.holiday-date-not-found", id);
    }
}
