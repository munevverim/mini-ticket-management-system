package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

import java.time.LocalDate;

public class HolidayDateConflictException extends ApiException {
    public HolidayDateConflictException(LocalDate date) {
        super(ErrorCode.HOLIDAY_DATE_CONFLICT, "error.sla.holiday-date-conflict", date);
    }
}
