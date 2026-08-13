package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.shared.api.PageResponse;
import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.exception.TicketNotFoundException;
import com.essa.ticket_management.ticket.infrastructure.persistence.*;
import com.essa.ticket_management.ticket.mapper.TicketMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.essa.ticket_management.ticket.domain.*;
import java.util.*;
@Service
@RequiredArgsConstructor
public class TicketQueryService {
    private final TicketRepository tickets;
    private final TicketMapper mapper;
    @Transactional(readOnly=true)
    public PageResponse<TicketResponse> getTickets(TicketFilter filter,Pageable pageable){
        return PageResponse.from(tickets.findAll(TicketSpecifications.from(filter),pageable).map(mapper::toResponse));
    }
    @Transactional(readOnly=true)
    public TicketResponse getTicket(Long id){return tickets.findDetailedById(id).map(mapper::toResponse).orElseThrow(()->new TicketNotFoundException(id));}

    @Transactional(readOnly=true)
    public TicketStatisticsResponse getStatistics(TicketFilter filter) {
        Map<TicketStatus, Long> byStatus = new EnumMap<>(TicketStatus.class);
        for (TicketStatus status : TicketStatus.values()) byStatus.put(status, 0L);
        Map<TicketPriority, Long> priorityCounts = new EnumMap<>(TicketPriority.class);
        for (TicketPriority priority : TicketPriority.values()) priorityCounts.put(priority, 0L);
        String search = filter.search() == null || filter.search().isBlank() ? null : filter.search().trim();
        tickets.countGroupedByStatus(search, filter.status(), filter.priority(), filter.assignedTo(), filter.createdBy())
                .forEach(row -> byStatus.put((TicketStatus) row[0], (Long) row[1]));
        tickets.countGroupedByPriority(search, filter.status(), filter.priority(), filter.assignedTo(), filter.createdBy())
                .forEach(row -> priorityCounts.put((TicketPriority) row[0], (Long) row[1]));
        long total = byStatus.values().stream().mapToLong(Long::longValue).sum();

        Map<TicketPriority, TicketStatisticsResponse.PriorityStatistics> byPriority =
                new EnumMap<>(TicketPriority.class);
        priorityCounts.forEach((priority, count) -> byPriority.put(priority,
                new TicketStatisticsResponse.PriorityStatistics(count,
                        total == 0 ? 0.0 : Math.round(count * 1000.0 / total) / 10.0)));
        return new TicketStatisticsResponse(total,
                Collections.unmodifiableMap(byStatus), Collections.unmodifiableMap(byPriority));
    }
}
