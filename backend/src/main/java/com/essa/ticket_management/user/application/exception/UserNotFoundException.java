package com.essa.ticket_management.user.application.exception;

import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;
import java.util.UUID;

public class UserNotFoundException extends ApiException {
    public UserNotFoundException(UUID id) {
        super(ErrorCode.USER_NOT_FOUND, "error.user.not-found", id);
    }
}
