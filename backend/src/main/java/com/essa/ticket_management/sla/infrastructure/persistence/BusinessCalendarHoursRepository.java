package com.essa.ticket_management.sla.infrastructure.persistence;

import com.essa.ticket_management.sla.domain.BusinessCalendarHours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusinessCalendarHoursRepository extends JpaRepository<BusinessCalendarHours, Long> {
    List<BusinessCalendarHours> findByCalendarIdOrderByDayOfWeekAsc(Long calendarId);

    void deleteByCalendarId(Long calendarId);
}
