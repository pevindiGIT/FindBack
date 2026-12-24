package com.findback.dto;

import com.findback.entity.Claim;
import com.findback.entity.ClaimStatus;

import java.time.Instant;
import java.time.LocalDate;

public record ClaimResponse(
        String code,
        String itemCode,
        String claimantName,
        String claimantContact,
        String proofDescription,
        LocalDate claimDate,
        ClaimStatus status,
        String rejectionReason,
        Instant reviewedAt) {

    public static ClaimResponse from(Claim c) {
        return new ClaimResponse(c.getPublicCode(),
                c.getItem().getPublicCode(), c.getClaimantName(),
                c.getClaimantContact(), c.getProofDescription(),
                c.getClaimDate(), c.getStatus(), c.getRejectionReason(),
                c.getReviewedAt());
    }
}
