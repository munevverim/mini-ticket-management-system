package com.essa.ticket_management.sla.infrastructure.persistence;

import com.essa.ticket_management.sla.domain.BusinessCalendar;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessCalendarRepository extends JpaRepository<BusinessCalendar, Long> {
}
