package com.essa.ticket_management.report.api;

import com.essa.ticket_management.report.api.dto.PerformanceReportResponse;
import com.essa.ticket_management.report.api.dto.TicketReportResponse;
import com.essa.ticket_management.report.api.dto.WorkloadReportResponse;
import com.essa.ticket_management.report.application.PerformanceReportService;
import com.essa.ticket_management.report.application.TicketReportService;
import com.essa.ticket_management.report.application.WorkloadReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final TicketReportService reports;
    private final WorkloadReportService workloadReports;
    private final PerformanceReportService performanceReports;

    @GetMapping("/tickets")
    public TicketReportResponse tickets(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) UUID assigneeId
    ) {
        return reports.getReport(from, to, assigneeId);
    }

    @GetMapping("/workload")
    public WorkloadReportResponse workload(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return workloadReports.getReport(from, to);
    }

    @GetMapping("/performance")
    public PerformanceReportResponse performance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return performanceReports.getReport(from, to);
    }
}
