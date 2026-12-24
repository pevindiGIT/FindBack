package service;

import model.Claim;
import model.ClaimStatus;
import model.FoundItem;
import model.Item;
import model.ItemStatus;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClaimService {

    private final List<Claim> claims = new ArrayList<>();
    private final FileStorageService storageService =
            new FileStorageService();
    private final ItemService itemService;
    private int nextClaimNumber = 1;

    public ClaimService(ItemService itemService) {
        this.itemService = itemService;
        loadClaims();
    }

    private void loadClaims() {
        try {
            claims.addAll(storageService.loadClaims());

            for (Claim c : claims) {
                if (c.getClaimId().matches("CL\\d+")) {
                    nextClaimNumber = Math.max(nextClaimNumber,
                            Integer.parseInt(c.getClaimId().substring(2)) + 1);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load claims: " + e.getMessage());
        }
    }

    private void saveClaims() {
        try {
            storageService.saveClaims(claims);
        } catch (IOException e) {
            System.out.println("Error saving claims: " + e.getMessage());
        }
    }

    public void submitClaim(String itemId, String claimantName,
                            String contact, String proof) {

        Item item = itemService.searchItemById(itemId);

        if (!(item instanceof FoundItem)) {
            System.out.println("\nNo found item with that ID.");
            return;
        }

        if (item.getStatus() != ItemStatus.FOUND) {
            System.out.println("\nItem is not available for claiming "
                    + "(status: " + item.getStatus() + ").");
            return;
        }

        String claimId = String.format("CL%03d", nextClaimNumber++);

        claims.add(new Claim(claimId, item.getItemId(), claimantName,
                contact, proof, LocalDate.now(), ClaimStatus.PENDING, ""));

        itemService.updateItemStatus(item, ItemStatus.CLAIM_PENDING);
        saveClaims();

        System.out.println("\nClaim submitted. Claim ID: " + claimId);
        System.out.println("Item status is now CLAIM_PENDING.");
    }

    public List<Claim> getPendingClaims() {

        List<Claim> pending = new ArrayList<>();

        for (Claim c : claims) {
            if (c.getStatus() == ClaimStatus.PENDING) {
                pending.add(c);
            }
        }

        return pending;
    }

    public void displayPendingClaims() {

        List<Claim> pending = getPendingClaims();

        if (pending.isEmpty()) {
            System.out.println("\nNo pending claims.");
            return;
        }

        System.out.println("\n===== PENDING CLAIMS =====");

        for (Claim c : pending) {
            c.displayDetails();
            System.out.println("----------------------------");
        }
    }

    public int countByStatus(ClaimStatus status) {

        int count = 0;

        for (Claim c : claims) {
            if (c.getStatus() == status) {
                count++;
            }
        }

        return count;
    }

    public void displayAllClaims() {

        if (claims.isEmpty()) {
            System.out.println("\nNo claims submitted yet.");
            return;
        }

        System.out.println("\n===== CLAIM HISTORY =====");

        for (Claim c : claims) {
            c.displayDetails();
            System.out.println("----------------------------");
        }
    }

    public void searchClaimById(String claimId) {

        for (Claim c : claims) {
            if (c.getClaimId().equalsIgnoreCase(claimId)) {
                System.out.println("\nClaim found!");
                c.displayDetails();
                return;
            }
        }

        System.out.println("\nClaim not found.");
    }

    public void displayRejectedClaims() {

        boolean found = false;

        for (Claim c : claims) {
            if (c.getStatus() == ClaimStatus.REJECTED) {
                if (!found) {
                    System.out.println("\n===== REJECTED CLAIMS =====");
                    found = true;
                }
                c.displayDetails();
                System.out.println("----------------------------");
            }
        }

        if (!found) {
            System.out.println("\nNo rejected claims.");
        }
    }

    // Approve: item -> APPROVED. Reject: item -> FOUND (claimable again).
    public void reviewClaim(String claimId, boolean approve,
                            String rejectionReason) {

        Claim claim = null;

        for (Claim c : getPendingClaims()) {
            if (c.getClaimId().equalsIgnoreCase(claimId)) {
                claim = c;
            }
        }

        if (claim == null) {
            System.out.println("\nNo pending claim with that ID.");
            return;
        }

        Item item = itemService.searchItemById(claim.getItemId());

        if (!approve) {
            if (rejectionReason == null || rejectionReason.isBlank()) {
                System.out.println("\nA rejection reason is required.");
                return;
            }
            claim.setRejectionReason(rejectionReason.trim());
        }

        claim.setStatus(approve ? ClaimStatus.APPROVED
                                : ClaimStatus.REJECTED);

        if (item != null) {
            itemService.updateItemStatus(item,
                    approve ? ItemStatus.APPROVED : ItemStatus.FOUND);
        }

        saveClaims();

        System.out.println("\nClaim " + claim.getClaimId() + " "
                + claim.getStatus() + ".");
    }
}
