package com.essa.ticket_management.shared.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Times every public method of every bean in an `application` package (the service layer in
 * every bounded context — TicketCommandService, RoleService, AuthenticationService, etc.) and
 * publishes it as the `app.method.duration` timer, tagged by class and method, for Prometheus/Grafana.
 * Spring AOP is proxy-based, so self-invocation within the same class is not intercepted.
 */
@Aspect
@Component
public class MethodTimingAspect {
    private final MeterRegistry registry;

    public MethodTimingAspect(MeterRegistry registry) {
        this.registry = registry;
    }

    @Around("execution(public * com.essa.ticket_management..application..*.*(..))")
    public Object time(ProceedingJoinPoint joinPoint) throws Throwable {
        Timer.Sample sample = Timer.start(registry);
        try {
            return joinPoint.proceed();
        } finally {
            sample.stop(Timer.builder("app.method.duration")
                    .description("Execution time of service-layer methods")
                    .tag("class", joinPoint.getSignature().getDeclaringType().getSimpleName())
                    .tag("method", joinPoint.getSignature().getName())
                    .publishPercentileHistogram()
                    .register(registry));
        }
    }
}
