package com.essa.ticket_management.auth.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "security.jwt")
public record JwtConfig(String secret, String issuer, Duration accessTokenExpiration,
                        Duration refreshTokenExpiration) {}
