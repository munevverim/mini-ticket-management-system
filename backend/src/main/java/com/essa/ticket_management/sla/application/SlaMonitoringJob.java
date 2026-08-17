package com.essa.ticket_management.sla.application;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SlaMonitoringJob {
    private static final Logger log = LoggerFactory.getLogger(SlaMonitoringJob.class);
    private final SlaMonitoringService monitoringService;

    @Value("${app.sla.monitoring.batch-size:200}")
    private int batchSize;

    @Scheduled(fixedDelayString = "${app.sla.monitoring.interval:60000}")
    public void monitor() {
        if (batchSize < 1) {
            log.warn("SLA monitoring skipped because batch size is invalid: {}", batchSize);
            return;
        }
        int processed = monitoringService.monitor(batchSize);
        if (processed > 0) log.info("SLA monitoring completed. processed={}", processed);
    }
}
