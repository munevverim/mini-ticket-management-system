package com.essa.ticket_management.sla.infrastructure.persistence;

import com.essa.ticket_management.sla.domain.HolidayCalendarDate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface HolidayCalendarDateRepository extends JpaRepository<HolidayCalendarDate, Long> {
    List<HolidayCalendarDate> findByHolidayCalendarIdOrderByHolidayDateAsc(Long holidayCalendarId);

    boolean existsByHolidayCalendarIdAndHolidayDate(Long holidayCalendarId, LocalDate holidayDate);
}
