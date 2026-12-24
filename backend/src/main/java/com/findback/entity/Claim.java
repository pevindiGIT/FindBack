package com.findback.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_code", nullable = false, updatable = false)
    private String publicCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false, updatable = false)
    private Item item;

    // The user who submitted the claim.
    @Column(name = "claimant_id")
    private Long claimantId;

    @Column(name = "claimant_name", nullable = false)
    private String claimantName;

    @Column(name = "claimant_contact", nullable = false)
    private String claimantContact;

    @Column(name = "proof_description", nullable = false)
    private String proofDescription;

    @Column(name = "claim_date", nullable = false)
    private LocalDate claimDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "reviewed_by")
    private Long reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Claim() {
    }

    public Claim(String publicCode, Item item, Long claimantId,
                 String claimantName, String claimantContact,
                 String proofDescription) {

        this.claimantId = claimantId;
        this.publicCode = publicCode;
        this.item = item;
        this.claimantName = claimantName;
        this.claimantContact = claimantContact;
        this.proofDescription = proofDescription;
        this.claimDate = LocalDate.now();
        this.status = ClaimStatus.PENDING;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public void approve(Long reviewerId) {
        status = ClaimStatus.APPROVED;
        reviewedBy = reviewerId;
        reviewedAt = Instant.now();
    }

    public void reject(Long reviewerId, String reason) {
        status = ClaimStatus.REJECTED;
        reviewedBy = reviewerId;
        rejectionReason = reason;
        reviewedAt = Instant.now();
    }

    public Long getId() { return id; }

    public String getPublicCode() { return publicCode; }

    public Item getItem() { return item; }

    public Long getClaimantId() { return claimantId; }

    public String getClaimantName() { return claimantName; }

    public String getClaimantContact() { return claimantContact; }

    public String getProofDescription() { return proofDescription; }

    public LocalDate getClaimDate() { return claimDate; }

    public ClaimStatus getStatus() { return status; }

    public String getRejectionReason() { return rejectionReason; }

    public Instant getReviewedAt() { return reviewedAt; }
}
