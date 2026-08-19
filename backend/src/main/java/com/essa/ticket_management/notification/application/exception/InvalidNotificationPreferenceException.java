package com.essa.ticket_management.notification.application.exception;

import com.essa.ticket_management.notification.domain.NotificationType;
import com.essa.ticket_management.shared.exception.ApiException;
import com.essa.ticket_management.shared.exception.ErrorCode;

public class InvalidNotificationPreferenceException extends ApiException {
    public InvalidNotificationPreferenceException(NotificationType type) {
        super(ErrorCode.NOTIFICATION_PREFERENCE_INVALID, "notification.preference.invalid", type);
    }
}
