package com.essa.ticket_management.comment.api.dto;
import jakarta.validation.constraints.*;
public record CreateCommentRequest(@NotBlank @Size(max=2000) String message) {}
