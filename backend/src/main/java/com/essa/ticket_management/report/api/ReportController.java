package com.essa.ticket_management.report.api;

import com.essa.ticket_management.report.api.dto.TicketReportResponse;
import com.essa.ticket_management.report.application.TicketReportService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final TicketReportService reports;

    @GetMapping("/tickets")
    public TicketReportResponse tickets(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) @Positive Long assigneeId
    ) {
        return reports.getReport(from, to, assigneeId);
    }
}
