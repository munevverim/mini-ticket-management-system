package com.essa.ticket_management.sla.api;

import com.essa.ticket_management.sla.api.dto.SlaPolicyResponse;
import com.essa.ticket_management.sla.api.dto.UpdateSlaPolicyRequest;
import com.essa.ticket_management.sla.application.SlaPolicyAdminService;
import com.essa.ticket_management.ticket.domain.TicketPriority;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sla/policies")
@RequiredArgsConstructor
public class SlaPolicyController {
    private final SlaPolicyAdminService service;

    @GetMapping
    public List<SlaPolicyResponse> list() {
        return service.list();
    }

    @PutMapping("/{priority}")
    public SlaPolicyResponse update(@PathVariable TicketPriority priority,
                                     @Valid @RequestBody UpdateSlaPolicyRequest request) {
        return service.update(priority, request);
    }
}
