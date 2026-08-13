package com.essa.ticket_management.shared.exception;
public class UnauthorizedException extends ApiException {
    public UnauthorizedException(){super(ErrorCode.UNAUTHORIZED,"error.auth.unauthorized");}
}
