package com.essa.ticket_management.shared.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    EMAIL_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "AUTH_EMAIL_ALREADY_EXISTS"
    ),

    INVALID_CREDENTIALS(
            HttpStatus.UNAUTHORIZED,
            "AUTH_INVALID_CREDENTIALS"
    ),

    USER_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "USER_NOT_FOUND"
    ),

    REFRESH_TOKEN_INVALID(
            HttpStatus.UNAUTHORIZED,
            "AUTH_REFRESH_TOKEN_INVALID"
    ),

    REFRESH_TOKEN_EXPIRED(
            HttpStatus.UNAUTHORIZED,
            "AUTH_REFRESH_TOKEN_EXPIRED"
    ),

    REFRESH_TOKEN_REVOKED(
            HttpStatus.UNAUTHORIZED,
            "AUTH_REFRESH_TOKEN_REVOKED"
    ),

    REFRESH_TOKEN_REUSE(
            HttpStatus.UNAUTHORIZED,
            "AUTH_REFRESH_TOKEN_REUSE"
    ),

    ACCESS_TOKEN_REVOKED(
            HttpStatus.UNAUTHORIZED,
            "AUTH_ACCESS_TOKEN_REVOKED"
    ),

    ACCESS_TOKEN_INVALID(
            HttpStatus.UNAUTHORIZED,
            "AUTH_ACCESS_TOKEN_INVALID"
    ),

    TOKEN_REVOCATION_UNAVAILABLE(
            HttpStatus.SERVICE_UNAVAILABLE,
            "AUTH_TOKEN_REVOCATION_UNAVAILABLE"
    ),

    TICKET_NOT_FOUND(HttpStatus.NOT_FOUND, "TICKET_NOT_FOUND"),
    TICKET_CLOSED(HttpStatus.CONFLICT, "TICKET_CLOSED"),
    TICKET_INVALID_STATUS_TRANSITION(HttpStatus.CONFLICT, "TICKET_INVALID_STATUS_TRANSITION"),
    TICKET_ASSIGNMENT_REQUIRED(HttpStatus.CONFLICT, "TICKET_ASSIGNMENT_REQUIRED"),
    TICKET_OPERATION_FORBIDDEN(HttpStatus.FORBIDDEN, "TICKET_OPERATION_FORBIDDEN"),

    UNAUTHORIZED(
            HttpStatus.UNAUTHORIZED,
            "UNAUTHORIZED"
    ),

    FORBIDDEN(
            HttpStatus.FORBIDDEN,
            "FORBIDDEN"
    ),

    VALIDATION_ERROR(
            HttpStatus.BAD_REQUEST,
            "VALIDATION_ERROR"
    ),

    INTERNAL_SERVER_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "INTERNAL_SERVER_ERROR"
    );

    private final HttpStatus status;
    private final String code;
}
