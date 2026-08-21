package com.essa.ticket_management.sla.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "holiday_calendars")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HolidayCalendar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @OneToMany(mappedBy = "holidayCalendar", fetch = FetchType.EAGER)
    private Set<HolidayCalendarDate> dates = new LinkedHashSet<>();

    public HolidayCalendar(String name) {
        this.name = name;
    }
}
