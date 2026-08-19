package com.essa.ticket_management.notification.api;

import java.util.UUID;

import com.essa.ticket_management.notification.api.dto.NotificationResponse;
import com.essa.ticket_management.notification.api.dto.MarkAllNotificationsReadResponse;
import com.essa.ticket_management.notification.application.NotificationService;
import com.essa.ticket_management.shared.api.PageResponse;
import com.essa.ticket_management.ticket.application.CurrentUserProvider;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService service;
    private final CurrentUserProvider currentUser;

    @GetMapping
    public PageResponse<NotificationResponse> list(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(currentUser.get(), PageRequest.of(page, size));
    }

    @GetMapping("/unread-count")
    public long unread() {
        return service.unread(currentUser.get());
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse read(@PathVariable Long id) {
        return service.markRead(id, currentUser.get());
    }

    @PatchMapping("/read-all")
    public MarkAllNotificationsReadResponse readAll() {
        return new MarkAllNotificationsReadResponse(service.markAllRead(currentUser.get()));
    }
}
