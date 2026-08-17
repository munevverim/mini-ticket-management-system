package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.shared.api.PageResponse;
import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.exception.TicketNotFoundException;
import com.essa.ticket_management.ticket.infrastructure.persistence.*;
import com.essa.ticket_management.ticket.mapper.TicketMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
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
    public Ticket getTicketEntity(Long id){return tickets.findDetailedById(id).orElseThrow(()->new TicketNotFoundException(id));}

    @Transactional(readOnly=true)
    public TicketStatisticsResponse getStatistics(TicketFilter filter) {
        Specification<Ticket> base = TicketSpecifications.from(filter);
        Map<TicketStatus, Long> byStatus = new EnumMap<>(TicketStatus.class);
        for (TicketStatus status : TicketStatus.values()) {
            byStatus.put(status, tickets.count(base.and(
                    (root, query, cb) -> cb.equal(root.get("status"), status))));
        }
        Map<TicketPriority, Long> priorityCounts = new EnumMap<>(TicketPriority.class);
        for (TicketPriority priority : TicketPriority.values()) {
            priorityCounts.put(priority, tickets.count(base.and(
                    (root, query, cb) -> cb.equal(root.get("priority"), priority))));
        }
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
