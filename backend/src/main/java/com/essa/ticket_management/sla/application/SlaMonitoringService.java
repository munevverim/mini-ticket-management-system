package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.notification.application.NotificationService;
import com.essa.ticket_management.notification.domain.NotificationType;
import com.essa.ticket_management.sla.domain.TicketSla;
import com.essa.ticket_management.sla.infrastructure.persistence.TicketSlaRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SlaMonitoringService {
    private static final Logger log = LoggerFactory.getLogger(SlaMonitoringService.class);
    private static final double WARNING_RATIO = 0.8;

    private final TicketSlaRepository ticketSlas;
    private final NotificationService notifications;
    private final Clock clock;

    @Transactional
    public int monitor(int batchSize) {
        Instant now = clock.instant();
        List<TicketSla> candidates = ticketSlas.findMonitoringCandidates(now, PageRequest.of(0, batchSize));
        for (TicketSla candidate : candidates) process(candidate.getTicket().getId(), now);
        return candidates.size();
    }

    private void process(Long ticketId, Instant now) {
        TicketSla sla = ticketSlas.findByTicketIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketSlaNotFoundException(ticketId));
        var ticket = sla.getTicket();

        if (sla.markResponseBreached(now)) {
            notifications.slaAlert(ticket, NotificationType.SLA_BREACHED, "İlk yanıt SLA ihlali",
                    "TAL-" + ticketId + " numaralı talebin ilk yanıt süresi aşıldı.");
            log.warn("Response SLA breached. ticketId={}", ticketId);
        } else if (sla.responseWarningDue(now, WARNING_RATIO)) {
            sla.markResponseWarningSent(now);
            notifications.slaAlert(ticket, NotificationType.SLA_WARNING, "İlk yanıt SLA uyarısı",
                    "TAL-" + ticketId + " numaralı talebin ilk yanıt süresinin %80'i doldu.");
        }

        if (sla.markResolutionBreached(now)) {
            notifications.slaAlert(ticket, NotificationType.SLA_BREACHED, "Çözüm SLA ihlali",
                    "TAL-" + ticketId + " numaralı talebin çözüm süresi aşıldı.");
            log.warn("Resolution SLA breached. ticketId={}", ticketId);
        } else if (sla.resolutionWarningDue(now, WARNING_RATIO)) {
            sla.markResolutionWarningSent(now);
            notifications.slaAlert(ticket, NotificationType.SLA_WARNING, "Çözüm SLA uyarısı",
                    "TAL-" + ticketId + " numaralı talebin çözüm süresinin %80'i doldu.");
        }
    }
}
