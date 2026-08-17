package com.essa.ticket_management.sla.api;

import com.essa.ticket_management.sla.api.dto.SlaOperationsResponse;
import com.essa.ticket_management.sla.application.SlaOperationsService;
import com.essa.ticket_management.sla.domain.SlaOperationalState;
import com.essa.ticket_management.sla.domain.SlaPhase;
import com.essa.ticket_management.ticket.domain.TicketPriority;
import com.essa.ticket_management.ticket.domain.TicketStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/sla/operations")
@RequiredArgsConstructor
@Validated
public class SlaOperationsController {
    private final SlaOperationsService service;

    @GetMapping
    public SlaOperationsResponse list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) SlaOperationalState state,
            @RequestParam(required = false) SlaPhase phase,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) TicketStatus ticketStatus,
            @RequestParam(required = false) UUID assigneeId,
            @RequestParam(defaultValue = "false") boolean unassigned,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.get(search, state, phase, priority, ticketStatus, assigneeId, unassigned, categoryId, page, size);
    }
}
