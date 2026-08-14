package com.essa.ticket_management.auth.api.dto; import jakarta.validation.constraints.*; public record ForgotPasswordRequest(@NotBlank @Email String email){}
