package com.essa.ticket_management.auth.application;

import com.essa.ticket_management.auth.api.dto.AuthResponse;

/**
 * Internal pairing of the JSON response body with the raw refresh token value. The controller
 * puts the refresh token in an HttpOnly cookie and serializes only {@link #response()} as the body.
 */
public record AuthResult(AuthResponse response, String refreshToken, boolean persistent) {}
