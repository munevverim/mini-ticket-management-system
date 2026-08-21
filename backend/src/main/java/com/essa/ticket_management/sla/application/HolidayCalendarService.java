package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.sla.api.dto.AddHolidayDateRequest;
import com.essa.ticket_management.sla.api.dto.CreateHolidayCalendarRequest;
import com.essa.ticket_management.sla.api.dto.HolidayCalendarResponse;
import com.essa.ticket_management.sla.domain.HolidayCalendar;
import com.essa.ticket_management.sla.domain.HolidayCalendarDate;
import com.essa.ticket_management.sla.infrastructure.persistence.HolidayCalendarDateRepository;
import com.essa.ticket_management.sla.infrastructure.persistence.HolidayCalendarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class HolidayCalendarService {
    private final HolidayCalendarRepository calendars;
    private final HolidayCalendarDateRepository dates;

    @Transactional(readOnly = true)
    public List<HolidayCalendarResponse> list() {
        return calendars.findAll().stream().map(this::toResponse).toList();
    }

    public HolidayCalendarResponse create(CreateHolidayCalendarRequest request) {
        HolidayCalendar saved = calendars.save(new HolidayCalendar(request.name().trim()));
        return toResponse(saved);
    }

    public HolidayCalendarResponse addDate(Long calendarId, AddHolidayDateRequest request) {
        HolidayCalendar calendar = calendars.findById(calendarId)
                .orElseThrow(() -> new HolidayCalendarNotFoundException(calendarId));
        if (dates.existsByHolidayCalendarIdAndHolidayDate(calendarId, request.date())) {
            throw new HolidayDateConflictException(request.date());
        }
        dates.save(new HolidayCalendarDate(calendar, request.date(),
                request.name() == null ? null : request.name().trim()));
        return toResponse(calendar);
    }

    public void removeDate(Long calendarId, Long dateId) {
        HolidayCalendarDate date = dates.findById(dateId)
                .filter(d -> d.getHolidayCalendar().getId().equals(calendarId))
                .orElseThrow(() -> new HolidayDateNotFoundException(dateId));
        dates.delete(date);
    }

    // Dates are read via a dedicated query rather than calendar.getDates(): that collection is
    // fetched eagerly once per persistence context and won't reflect a date this same request
    // just added or removed.
    private HolidayCalendarResponse toResponse(HolidayCalendar calendar) {
        List<HolidayCalendarResponse.DateEntry> entries = dates.findByHolidayCalendarIdOrderByHolidayDateAsc(calendar.getId()).stream()
                .map(d -> new HolidayCalendarResponse.DateEntry(d.getId(), d.getHolidayDate(), d.getName()))
                .toList();
        return new HolidayCalendarResponse(calendar.getId(), calendar.getName(), entries);
    }
}
