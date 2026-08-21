package com.essa.ticket_management.sla.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

/**
 * A named set of working hours (plus an optional holiday calendar) an SLA policy can run
 * against instead of the default continuous 24/7 clock. Hours and holiday dates are tiny,
 * rarely-changing reference data, so both are fetched eagerly — that lets SLA calculation
 * code (TicketSla, BusinessCalendarClock) read them as plain in-memory data without needing
 * a repository dependency of its own.
 */
@Entity
@Table(name = "business_calendars")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BusinessCalendar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String timezone;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "holiday_calendar_id")
    private HolidayCalendar holidayCalendar;

    @OneToMany(mappedBy = "calendar", fetch = FetchType.EAGER)
    private Set<BusinessCalendarHours> hours = new LinkedHashSet<>();

    public BusinessCalendar(String name, String timezone, HolidayCalendar holidayCalendar) {
        this.name = name;
        this.timezone = timezone;
        this.holidayCalendar = holidayCalendar;
    }

    public void update(String name, String timezone, HolidayCalendar holidayCalendar) {
        this.name = name;
        this.timezone = timezone;
        this.holidayCalendar = holidayCalendar;
    }

    public Optional<BusinessCalendarHours> windowFor(DayOfWeek day) {
        return hours.stream().filter(h -> h.getDayOfWeek() == day.getValue()).findFirst();
    }

    public boolean isHoliday(LocalDate date) {
        return holidayCalendar != null && holidayCalendar.getDates().stream()
                .anyMatch(d -> d.getHolidayDate().equals(date));
    }
}
