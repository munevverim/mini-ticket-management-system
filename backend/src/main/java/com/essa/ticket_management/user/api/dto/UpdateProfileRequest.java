package com.essa.ticket_management.user.api.dto;
import jakarta.validation.constraints.*;
public record UpdateProfileRequest(@NotBlank @Size(max=100) String name,@NotBlank @Size(max=100) String surname) {}
