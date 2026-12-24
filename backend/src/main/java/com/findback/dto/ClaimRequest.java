package com.findback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClaimRequest(
        @NotBlank(message = "itemCode must not be blank")
        @Pattern(regexp = "(?i)FB\\d+", message = "itemCode must look like FB001")
        String itemCode,

        @NotBlank(message = "claimantName must not be blank")
        @Size(max = 150, message = "claimantName must be at most 150 characters")
        String claimantName,

        @NotBlank(message = "claimantContact must not be blank")
        @Size(max = 255, message = "claimantContact must be at most 255 characters")
        String claimantContact,

        @NotBlank(message = "proofDescription must not be blank")
        @Size(max = 2000, message = "proofDescription must be at most 2000 characters")
        String proofDescription) {
}
