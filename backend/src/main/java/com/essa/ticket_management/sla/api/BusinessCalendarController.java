package com.essa.ticket_management.sla.api;

import com.essa.ticket_management.sla.api.dto.BusinessCalendarResponse;
import com.essa.ticket_management.sla.api.dto.SaveBusinessCalendarRequest;
import com.essa.ticket_management.sla.api.dto.UpdateBusinessCalendarHoursRequest;
import com.essa.ticket_management.sla.application.BusinessCalendarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sla/business-calendars")
@RequiredArgsConstructor
public class BusinessCalendarController {
    private final BusinessCalendarService service;

    @GetMapping
    public List<BusinessCalendarResponse> list() {
        return service.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BusinessCalendarResponse create(@Valid @RequestBody SaveBusinessCalendarRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public BusinessCalendarResponse update(@PathVariable Long id, @Valid @RequestBody SaveBusinessCalendarRequest request) {
        return service.update(id, request);
    }

    @PutMapping("/{id}/hours")
    public BusinessCalendarResponse updateHours(@PathVariable Long id, @Valid @RequestBody UpdateBusinessCalendarHoursRequest request) {
        return service.updateHours(id, request);
    }
}
