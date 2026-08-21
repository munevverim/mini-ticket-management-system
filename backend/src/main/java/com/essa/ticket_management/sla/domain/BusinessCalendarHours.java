package com.essa.ticket_management.sla.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Entity
@Table(name = "business_calendar_hours")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BusinessCalendarHours {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "calendar_id", nullable = false)
    private BusinessCalendar calendar;

    /** ISO-8601: 1=Monday .. 7=Sunday, matching {@link java.time.DayOfWeek#getValue()}. */
    @Column(name = "day_of_week", nullable = false)
    private int dayOfWeek;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    public BusinessCalendarHours(BusinessCalendar calendar, int dayOfWeek, LocalTime startTime, LocalTime endTime) {
        this.calendar = calendar;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }
}
