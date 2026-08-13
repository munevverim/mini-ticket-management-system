package com.essa.ticket_management.auth.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class EmailAlreadyExistsException extends ApiException {

    public EmailAlreadyExistsException() {
        super(
                ErrorCode.EMAIL_ALREADY_EXISTS,
                "error.auth.email-already-exists"
        );
    }
}