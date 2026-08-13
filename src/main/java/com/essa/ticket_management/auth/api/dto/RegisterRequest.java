package com.essa.ticket_management.auth.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "{validation.auth.name.required}")
        @Size(
                max = 100,
                message = "{validation.auth.name.max-size}"
        )
        String name,

        @NotBlank(message = "{validation.auth.surname.required}")
        @Size(
                max = 100,
                message = "{validation.auth.surname.max-size}"
        )
        String surname,

        @NotBlank(message = "{validation.auth.email.required}")
        @Email(message = "{validation.auth.email.invalid}")
        @Size(
                max = 255,
                message = "{validation.auth.email.max-size}"
        )
        String email,

        @NotBlank(message = "{validation.auth.password.required}")
        @Size(
                min = 8,
                max = 128,
                message = "{validation.auth.password.size}"
        )
        String password

) {
}