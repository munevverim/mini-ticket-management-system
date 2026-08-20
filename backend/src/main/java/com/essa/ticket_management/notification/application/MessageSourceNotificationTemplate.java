package com.essa.ticket_management.notification.application;

import com.essa.ticket_management.notification.domain.NotificationType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.function.Function;

@RequiredArgsConstructor
class MessageSourceNotificationTemplate implements NotificationTemplate {
    private final NotificationType type;
    private final String titleKey;
    private final String messageKey;
    private final Function<NotificationTemplateContext, Object[]> arguments;
    private final MessageSource messageSource;

    @Override
    public NotificationType type() {
        return type;
    }

    @Override
    public String title(NotificationTemplateContext context) {
        return message(titleKey);
    }

    @Override
    public String message(NotificationTemplateContext context) {
        return message(messageKey, arguments.apply(context));
    }

    private String message(String key, Object... arguments) {
        return messageSource.getMessage(key, arguments, LocaleContextHolder.getLocale());
    }
}
