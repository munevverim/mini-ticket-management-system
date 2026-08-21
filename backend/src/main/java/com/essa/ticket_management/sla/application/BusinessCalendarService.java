package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.sla.api.dto.BusinessCalendarResponse;
import com.essa.ticket_management.sla.api.dto.SaveBusinessCalendarRequest;
import com.essa.ticket_management.sla.api.dto.UpdateBusinessCalendarHoursRequest;
import com.essa.ticket_management.sla.domain.BusinessCalendar;
import com.essa.ticket_management.sla.domain.BusinessCalendarHours;
import com.essa.ticket_management.sla.domain.HolidayCalendar;
import com.essa.ticket_management.sla.infrastructure.persistence.BusinessCalendarHoursRepository;
import com.essa.ticket_management.sla.infrastructure.persistence.BusinessCalendarRepository;
import com.essa.ticket_management.sla.infrastructure.persistence.HolidayCalendarRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BusinessCalendarService {
    private final BusinessCalendarRepository calendars;
    private final BusinessCalendarHoursRepository hours;
    private final HolidayCalendarRepository holidayCalendars;

    @Transactional(readOnly = true)
    public List<BusinessCalendarResponse> list() {
        return calendars.findAll().stream().map(this::toResponse).toList();
    }

    public BusinessCalendarResponse create(SaveBusinessCalendarRequest request) {
        HolidayCalendar holidayCalendar = resolveHolidayCalendar(request.holidayCalendarId());
        BusinessCalendar saved = calendars.save(
                new BusinessCalendar(request.name().trim(), request.timezone().trim(), holidayCalendar));
        return toResponse(saved);
    }

    public BusinessCalendarResponse update(Long id, SaveBusinessCalendarRequest request) {
        BusinessCalendar calendar = calendars.findById(id)
                .orElseThrow(() -> new BusinessCalendarNotFoundException(id));
        HolidayCalendar holidayCalendar = resolveHolidayCalendar(request.holidayCalendarId());
        calendar.update(request.name().trim(), request.timezone().trim(), holidayCalendar);
        return toResponse(calendar);
    }

    public BusinessCalendarResponse updateHours(Long id, UpdateBusinessCalendarHoursRequest request) {
        BusinessCalendar calendar = calendars.findById(id)
                .orElseThrow(() -> new BusinessCalendarNotFoundException(id));
        if (request.hours().stream().anyMatch(h -> !h.endTime().isAfter(h.startTime()))) {
            throw new BusinessCalendarHoursInvalidException();
        }
        hours.deleteByCalendarId(id);
        // Flush the deletion before inserting the replacement rows: BusinessCalendarHours uses
        // GenerationType.IDENTITY, so save() below inserts immediately, while the delete above is
        // otherwise deferred to flush time. Without this, an old and new row for the same day
        // briefly coexist and violate uk_business_calendar_hours_day.
        hours.flush();
        request.hours().forEach(h -> hours.save(new BusinessCalendarHours(calendar, h.dayOfWeek(), h.startTime(), h.endTime())));
        return toResponse(calendar);
    }

    private HolidayCalendar resolveHolidayCalendar(Long holidayCalendarId) {
        return holidayCalendarId == null ? null
                : holidayCalendars.findById(holidayCalendarId)
                        .orElseThrow(() -> new HolidayCalendarNotFoundException(holidayCalendarId));
    }

    // Hours are read via a dedicated query rather than calendar.getHours(): see
    // HolidayCalendarService.toResponse() for why an eagerly-fetched collection can be stale
    // within the same request that just replaced it.
    private BusinessCalendarResponse toResponse(BusinessCalendar calendar) {
        List<BusinessCalendarResponse.HourEntry> entries = hours.findByCalendarIdOrderByDayOfWeekAsc(calendar.getId()).stream()
                .map(h -> new BusinessCalendarResponse.HourEntry(h.getDayOfWeek(), h.getStartTime(), h.getEndTime()))
                .toList();
        HolidayCalendar holidayCalendar = calendar.getHolidayCalendar();
        return new BusinessCalendarResponse(calendar.getId(), calendar.getName(), calendar.getTimezone(),
                holidayCalendar == null ? null : holidayCalendar.getId(),
                holidayCalendar == null ? null : holidayCalendar.getName(),
                entries);
    }
}
