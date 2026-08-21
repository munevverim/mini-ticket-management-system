package com.essa.ticket_management.sla.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "holiday_calendar_dates")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HolidayCalendarDate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "holiday_calendar_id", nullable = false)
    private HolidayCalendar holidayCalendar;

    @Column(name = "holiday_date", nullable = false)
    private LocalDate holidayDate;

    @Column(length = 100)
    private String name;

    public HolidayCalendarDate(HolidayCalendar holidayCalendar, LocalDate holidayDate, String name) {
        this.holidayCalendar = holidayCalendar;
        this.holidayDate = holidayDate;
        this.name = name;
    }
}
