package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.sla.api.dto.SlaPolicyResponse;
import com.essa.ticket_management.sla.api.dto.UpdateSlaPolicyRequest;
import com.essa.ticket_management.sla.domain.BusinessCalendar;
import com.essa.ticket_management.sla.domain.SlaPolicy;
import com.essa.ticket_management.sla.infrastructure.persistence.BusinessCalendarRepository;
import com.essa.ticket_management.sla.infrastructure.persistence.SlaPolicyRepository;
import com.essa.ticket_management.ticket.domain.TicketPriority;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class SlaPolicyAdminService {
    private final SlaPolicyRepository policies;
    private final BusinessCalendarRepository calendars;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<SlaPolicyResponse> list() {
        return policies.findByActiveTrueAndEffectiveToIsNull().stream()
                .sorted(Comparator.comparing(SlaPolicy::getPriority))
                .map(this::toResponse)
                .toList();
    }

    public SlaPolicyResponse update(TicketPriority priority, UpdateSlaPolicyRequest request) {
        if (request.responseTargetSeconds() >= request.resolutionTargetSeconds()) {
            throw new SlaPolicyInvalidException();
        }
        BusinessCalendar calendar = request.calendarId() == null ? null
                : calendars.findById(request.calendarId())
                        .orElseThrow(() -> new BusinessCalendarNotFoundException(request.calendarId()));

        Instant now = clock.instant();
        Optional<SlaPolicy> current = policies.findActiveForUpdate(priority);
        int nextVersion = current.map(p -> p.getVersion() + 1).orElse(1);
        current.ifPresent(p -> p.close(now));
        // Flush the close() update before inserting the new active row: SlaPolicy uses
        // GenerationType.IDENTITY, so save() below inserts immediately, while the close()
        // update is otherwise deferred to flush time. Without this, both rows are briefly
        // active=true and violate uk_sla_policy_active_priority.
        policies.flush();
        SlaPolicy created = policies.save(new SlaPolicy(request.name(), priority, nextVersion,
                request.responseTargetSeconds(), request.resolutionTargetSeconds(), now, calendar));
        return toResponse(created);
    }

    private SlaPolicyResponse toResponse(SlaPolicy p) {
        BusinessCalendar calendar = p.getCalendar();
        return new SlaPolicyResponse(p.getId(), p.getName(), p.getPriority(), p.getVersion(),
                p.getResponseTargetSeconds(), p.getResolutionTargetSeconds(), p.getEffectiveFrom(),
                calendar == null ? null : calendar.getId(), calendar == null ? null : calendar.getName());
    }
}
