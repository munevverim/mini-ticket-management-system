package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.TicketFilter;
import com.essa.ticket_management.ticket.domain.*;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import com.essa.ticket_management.ticket.mapper.TicketMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketQueryServiceTest {
    @Mock TicketRepository tickets;
    @Mock TicketMapper mapper;
    @InjectMocks TicketQueryService service;

    @Test
    void returnsDashboardStatisticsWithZeroFilledGroupsAndPercentages() {
        TicketFilter filter = new TicketFilter(null, null, null, null, null);
        when(tickets.countGroupedByStatus(null,null,null,null,null)).thenReturn(List.of(
                new Object[]{TicketStatus.OPEN, 3L}, new Object[]{TicketStatus.IN_PROGRESS, 1L}));
        when(tickets.countGroupedByPriority(null,null,null,null,null)).thenReturn(List.of(
                new Object[]{TicketPriority.HIGH, 1L}, new Object[]{TicketPriority.MEDIUM, 3L}));

        var result = service.getStatistics(filter);

        assertEquals(4, result.total());
        assertEquals(0, result.byStatus().get(TicketStatus.CLOSED));
        assertEquals(25.0, result.byPriority().get(TicketPriority.HIGH).percentage());
        assertEquals(0.0, result.byPriority().get(TicketPriority.CRITICAL).percentage());
    }

    @Test
    void normalizesBlankSearchBeforeStatisticsQuery() {
        TicketFilter filter = new TicketFilter("   ", TicketStatus.OPEN, null, null, null);
        when(tickets.countGroupedByStatus(null,TicketStatus.OPEN,null,null,null)).thenReturn(List.of());
        when(tickets.countGroupedByPriority(null,TicketStatus.OPEN,null,null,null)).thenReturn(List.of());

        assertEquals(0, service.getStatistics(filter).total());
    }
}
