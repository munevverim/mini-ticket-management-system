package com.essa.ticket_management.sla.api;

import com.essa.ticket_management.sla.api.dto.AddHolidayDateRequest;
import com.essa.ticket_management.sla.api.dto.CreateHolidayCalendarRequest;
import com.essa.ticket_management.sla.api.dto.HolidayCalendarResponse;
import com.essa.ticket_management.sla.application.HolidayCalendarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sla/holiday-calendars")
@RequiredArgsConstructor
public class HolidayCalendarController {
    private final HolidayCalendarService service;

    @GetMapping
    public List<HolidayCalendarResponse> list() {
        return service.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HolidayCalendarResponse create(@Valid @RequestBody CreateHolidayCalendarRequest request) {
        return service.create(request);
    }

    @PostMapping("/{id}/dates")
    @ResponseStatus(HttpStatus.CREATED)
    public HolidayCalendarResponse addDate(@PathVariable Long id, @Valid @RequestBody AddHolidayDateRequest request) {
        return service.addDate(id, request);
    }

    @DeleteMapping("/{id}/dates/{dateId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeDate(@PathVariable Long id, @PathVariable Long dateId) {
        service.removeDate(id, dateId);
    }
}
