package com.essa.ticket_management.user.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class UserNotFoundException extends ApiException {
    public UserNotFoundException(Long id) {
        super(ErrorCode.USER_NOT_FOUND, "error.user.not-found", id);
    }
}
