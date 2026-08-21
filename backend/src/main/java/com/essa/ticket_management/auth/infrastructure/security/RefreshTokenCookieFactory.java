package com.essa.ticket_management.auth.infrastructure.security;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Builds the HttpOnly refresh-token cookie. Kept out of the controller so login/refresh/logout
 * all agree on the same flags (path, SameSite, Secure) instead of re-deriving them per call site.
 */
@Component
public class RefreshTokenCookieFactory {
    static final String COOKIE_NAME = "refreshToken";

    private final JwtConfig jwtConfig;
    private final CookieProperties cookieProperties;

    public RefreshTokenCookieFactory(JwtConfig jwtConfig, CookieProperties cookieProperties) {
        this.jwtConfig = jwtConfig;
        this.cookieProperties = cookieProperties;
    }

    /** persistent=false yields a session cookie (no Max-Age) that the browser drops on close. */
    public ResponseCookie issue(String value, boolean persistent) {
        ResponseCookie.ResponseCookieBuilder builder = base(value);
        if (persistent) builder.maxAge(jwtConfig.refreshTokenExpiration());
        return builder.build();
    }

    public ResponseCookie clear() {
        return base("").maxAge(Duration.ZERO).build();
    }

    private ResponseCookie.ResponseCookieBuilder base(String value) {
        return ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true)
                .secure(cookieProperties.secure())
                .sameSite(cookieProperties.sameSite())
                .path("/api/auth");
    }
}
