package com.essa.ticket_management.notification.api;

import com.essa.ticket_management.notification.api.dto.*;
import com.essa.ticket_management.notification.application.NotificationPreferenceService;
import com.essa.ticket_management.ticket.application.CurrentUserProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notification-preferences")
@RequiredArgsConstructor
public class NotificationPreferenceController {
    private final NotificationPreferenceService service;
    private final CurrentUserProvider currentUser;

    @GetMapping
    public List<NotificationPreferenceResponse> list() {
        return service.list(currentUser.get());
    }

    @PutMapping
    public List<NotificationPreferenceResponse> update(
            @Valid @RequestBody UpdateNotificationPreferencesRequest request) {
        return service.update(currentUser.get(), request);
    }
}
