package com.findback.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// There is deliberately no role field: registration always creates a USER.
public record RegisterRequest(
        @NotBlank(message = "email must not be blank")
        @Email(message = "email must be a valid address")
        @Size(max = 255, message = "email must be at most 255 characters")
        String email,

        @NotBlank(message = "fullName must not be blank")
        @Size(max = 150, message = "fullName must be at most 150 characters")
        String fullName,

        // BCrypt only uses the first 72 bytes, so longer passwords are refused.
        @NotBlank(message = "password must not be blank")
        @Size(min = 8, max = 72, message = "password must be 8 to 72 characters")
        String password) {
}
