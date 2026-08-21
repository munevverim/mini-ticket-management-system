package com.essa.ticket_management.sla.domain;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Advances a starting instant by a duration of "business time" instead of wall-clock time,
 * skipping whatever a {@link BusinessCalendar} marks as non-working (outside its daily hours,
 * or a holiday). A null calendar means the existing, unrestricted 24/7 behaviour.
 */
public final class BusinessCalendarClock {
    private static final int MAX_DAYS_SEARCHED = 400;

    private BusinessCalendarClock() {}

    public static Instant addBusinessDuration(Instant start, Duration duration, BusinessCalendar calendar) {
        if (calendar == null) return start.plus(duration);

        ZoneId zone = ZoneId.of(calendar.getTimezone());
        ZonedDateTime cursor = start.atZone(zone);
        long remainingSeconds = duration.getSeconds();

        for (int daysSearched = 0; daysSearched <= MAX_DAYS_SEARCHED; daysSearched++) {
            var window = calendar.windowFor(cursor.getDayOfWeek());
            boolean holiday = calendar.isHoliday(cursor.toLocalDate());

            if (window.isEmpty() || holiday) {
                cursor = startOfNextDay(cursor);
                continue;
            }

            ZonedDateTime windowStart = cursor.toLocalDate().atTime(window.get().getStartTime()).atZone(zone);
            ZonedDateTime windowEnd = cursor.toLocalDate().atTime(window.get().getEndTime()).atZone(zone);
            if (cursor.isBefore(windowStart)) cursor = windowStart;
            if (!cursor.isBefore(windowEnd)) {
                cursor = startOfNextDay(cursor);
                continue;
            }

            long availableSeconds = Duration.between(cursor, windowEnd).getSeconds();
            if (remainingSeconds <= availableSeconds) {
                return cursor.plusSeconds(remainingSeconds).toInstant();
            }
            remainingSeconds -= availableSeconds;
            cursor = startOfNextDay(cursor);
        }

        throw new IllegalStateException("Business calendar '" + calendar.getName()
                + "' has no working hours within " + MAX_DAYS_SEARCHED + " days — check its configuration.");
    }

    private static ZonedDateTime startOfNextDay(ZonedDateTime cursor) {
        return cursor.toLocalDate().plusDays(1).atStartOfDay(cursor.getZone());
    }
}
