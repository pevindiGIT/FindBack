package com.findback.dto;

import com.findback.entity.ItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateItemRequest(
        @NotNull(message = "type is required (LOST or FOUND)")
        ItemType type,

        @NotBlank(message = "name must not be blank")
        @Size(max = 150, message = "name must be at most 150 characters")
        String name,

        @NotBlank(message = "category must not be blank")
        @Size(max = 100, message = "category must be at most 100 characters")
        String category,

        @NotBlank(message = "location must not be blank")
        @Size(max = 200, message = "location must be at most 200 characters")
        String location,

        @NotNull(message = "eventDate is required (YYYY-MM-DD)")
        @PastOrPresent(message = "eventDate must not be in the future")
        LocalDate eventDate,

        @NotBlank(message = "description must not be blank")
        @Size(max = 2000, message = "description must be at most 2000 characters")
        String description,

        @NotBlank(message = "contact must not be blank")
        @Size(max = 255, message = "contact must be at most 255 characters")
        String contact) {
}
