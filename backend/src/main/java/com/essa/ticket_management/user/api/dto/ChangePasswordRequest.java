package com.essa.ticket_management.user.api.dto;

import com.essa.ticket_management.auth.validation.StrongPassword;
import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(
        @NotBlank(message = "{validation.user.current-password.required}") String currentPassword,
        @StrongPassword String newPassword
) {
}
