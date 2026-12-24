package model;

import java.time.LocalDate;

public class Claim {

    private final String claimId;
    private final String itemId;
    private final String claimantName;
    private final String claimantContact;
    private final String proofDescription;
    private final LocalDate claimDate;
    private ClaimStatus status;
    private String rejectionReason;

    public Claim(String claimId, String itemId, String claimantName,
                 String claimantContact, String proofDescription,
                 LocalDate claimDate, ClaimStatus status,
                 String rejectionReason) {

        this.claimId = claimId;
        this.itemId = itemId;
        this.claimantName = claimantName;
        this.claimantContact = claimantContact;
        this.proofDescription = proofDescription;
        this.claimDate = claimDate;
        this.status = status;
        this.rejectionReason = rejectionReason;
    }

    public String getClaimId() { return claimId; }

    public String getItemId() { return itemId; }

    public String getClaimantName() { return claimantName; }

    public String getClaimantContact() { return claimantContact; }

    public String getProofDescription() { return proofDescription; }

    public LocalDate getClaimDate() { return claimDate; }

    public ClaimStatus getStatus() { return status; }

    public String getRejectionReason() { return rejectionReason; }

    public void setRejectionReason(String reason) {
        this.rejectionReason = reason;
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }

    public void displayDetails() {

        System.out.println("Claim ID: " + claimId);
        System.out.println("Item ID: " + itemId);
        System.out.println("Claimant: " + claimantName);
        System.out.println("Contact: " + claimantContact);
        System.out.println("Proof of ownership: " + proofDescription);
        System.out.println("Claim date: " + claimDate);
        System.out.println("Claim status: " + status);

        if (status == ClaimStatus.REJECTED) {
            System.out.println("Rejection reason: " + rejectionReason);
        }
    }
}
