package com.essa.ticket_management.report.application;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class InvalidReportDateRangeException extends ApiException {
    public InvalidReportDateRangeException() {
        super(ErrorCode.REPORT_DATE_RANGE_INVALID, "error.report.date-range-invalid");
    }
}
