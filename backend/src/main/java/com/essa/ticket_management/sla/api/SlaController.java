package com.essa.ticket_management.sla.api;

import com.essa.ticket_management.sla.api.dto.TicketSlaResponse;
import com.essa.ticket_management.sla.application.SlaTrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets/{ticketId}/sla")
@RequiredArgsConstructor
public class SlaController {
    private final SlaTrackingService slaTrackingService;

    @GetMapping
    public TicketSlaResponse get(@PathVariable Long ticketId) {
        return slaTrackingService.get(ticketId);
    }
}
