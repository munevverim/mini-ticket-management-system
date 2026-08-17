package com.essa.ticket_management.ticket.infrastructure.persistence;

import com.essa.ticket_management.ticket.api.dto.TicketFilter;
import com.essa.ticket_management.ticket.domain.TicketPriority;
import com.essa.ticket_management.ticket.domain.TicketStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static com.essa.ticket_management.TestIds.id;

class TicketSpecificationsTest {

    @Test
    void buildsSpecificationWhenAllFiltersAreNull() {
        var filter = new TicketFilter(null, null, null, null, null);

        var specification = assertDoesNotThrow(() -> TicketSpecifications.from(filter));

        assertNotNull(specification);
    }

    @Test
    void buildsSpecificationWithOnlySomeFiltersPresent() {
        var filter = new TicketFilter(null, TicketStatus.OPEN, null, null, id(12));

        var specification = assertDoesNotThrow(() -> TicketSpecifications.from(filter));

        assertNotNull(specification);
    }

    @Test
    void buildsSpecificationWithEveryFilterPresent() {
        var filter = new TicketFilter("sunucu", TicketStatus.IN_PROGRESS,
                TicketPriority.HIGH, id(7), id(12));

        var specification = assertDoesNotThrow(() -> TicketSpecifications.from(filter));

        assertNotNull(specification);
    }
}
