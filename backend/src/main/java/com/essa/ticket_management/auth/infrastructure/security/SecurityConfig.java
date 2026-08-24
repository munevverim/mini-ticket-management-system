package com.essa.ticket_management.auth.infrastructure.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import java.util.List;
import com.essa.ticket_management.shared.config.CorsProperties;

@Configuration
@EnableConfigurationProperties({JwtConfig.class, CorsProperties.class, CookieProperties.class})
public class SecurityConfig {
    private final CorsProperties corsProperties;

    public SecurityConfig(CorsProperties corsProperties) {
        this.corsProperties = corsProperties;
    }
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter) throws Exception {
        return http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/api/health", "/error", "/ws", "/ws/**", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**", "/actuator/health", "/actuator/prometheus").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/users/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/users/**").hasAuthority("PERM_USER_VIEW")
                        .requestMatchers(HttpMethod.GET, "/api/roles/**").hasAnyAuthority("PERM_ROLE_MANAGE", "PERM_USER_MANAGE_ROLE")
                        .requestMatchers(HttpMethod.POST, "/api/roles/**").hasAuthority("PERM_ROLE_MANAGE")
                        .requestMatchers(HttpMethod.PUT, "/api/roles/**").hasAuthority("PERM_ROLE_MANAGE")
                        .requestMatchers(HttpMethod.DELETE, "/api/roles/**").hasAuthority("PERM_ROLE_MANAGE")
                        .requestMatchers(HttpMethod.GET, "/api/reports/**").hasAuthority("PERM_REPORT_VIEW")
                        .requestMatchers(HttpMethod.GET, "/api/sla/**").hasAuthority("PERM_SLA_VIEW")
                        .requestMatchers(HttpMethod.POST, "/api/ticket-categories", "/api/ticket-categories/**").hasAuthority("PERM_TICKET_CATEGORY_MANAGE")
                        .requestMatchers(HttpMethod.PUT, "/api/sla/policies/**").hasAuthority("PERM_SLA_POLICY_MANAGE")
                        .requestMatchers(HttpMethod.POST, "/api/sla/business-calendars/**", "/api/sla/holiday-calendars/**").hasAuthority("PERM_SLA_CALENDAR_MANAGE")
                        .requestMatchers(HttpMethod.PUT, "/api/sla/business-calendars/**").hasAuthority("PERM_SLA_CALENDAR_MANAGE")
                        .requestMatchers(HttpMethod.DELETE, "/api/sla/holiday-calendars/**").hasAuthority("PERM_SLA_CALENDAR_MANAGE")
                        .requestMatchers(HttpMethod.PATCH, "/api/users/*/role").hasAuthority("PERM_USER_MANAGE_ROLE")
                        .requestMatchers(HttpMethod.PATCH, "/api/tickets/*/assign").hasAuthority("PERM_TICKET_ASSIGN")
                        .requestMatchers("/api/automation-rules/**").hasAuthority("PERM_AUTOMATION_RULE_MANAGE")
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(corsProperties.allowedOrigins());
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept-Language", "Idempotency-Key"));
        configuration.setExposedHeaders(List.of("Retry-After", "X-Request-ID"));
        configuration.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
