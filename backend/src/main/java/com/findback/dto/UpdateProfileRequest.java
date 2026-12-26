package com.findback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Only name and contact. Email and role cannot be changed through this API.
public record UpdateProfileRequest(
        @NotBlank(message = "fullName must not be blank")
        @Size(max = 150, message = "fullName must be at most 150 characters")
        String fullName,

        // Optional: blank clears it.
        @Size(max = 255, message = "contact must be at most 255 characters")
        String contact) {
}
