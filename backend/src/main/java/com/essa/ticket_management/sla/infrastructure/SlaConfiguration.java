package com.essa.ticket_management.sla.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class SlaConfiguration {
    @Bean
    Clock systemClock() {
        return Clock.systemUTC();
    }
}
