package com.findback.service;

import com.findback.dto.ClaimRequest;
import com.findback.dto.ClaimResponse;
import com.findback.entity.Claim;
import com.findback.entity.ClaimStatus;
import com.findback.entity.Item;
import com.findback.entity.ItemStatus;
import com.findback.entity.ItemType;
import com.findback.exception.BadRequestException;
import com.findback.exception.ConflictException;
import com.findback.exception.NotFoundException;
import com.findback.repository.ClaimRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ItemService itemService;

    public ClaimService(ClaimRepository claimRepository,
                        ItemService itemService) {
        this.claimRepository = claimRepository;
        this.itemService = itemService;
    }

    // Only a FOUND item can be claimed; it then becomes CLAIM_PENDING.
    @Transactional
    public ClaimResponse submit(ClaimRequest req) {

        Item item = itemService.findEntity(req.itemCode());

        if (item.getType() != ItemType.FOUND) {
            throw new ConflictException("Only found items can be claimed.");
        }

        if (item.getStatus() != ItemStatus.FOUND) {
            throw new ConflictException(
                    "Item is not available for claiming (status: "
                            + item.getStatus() + ").");
        }

        String code = String.format("CL%03d", claimRepository.nextCodeNumber());

        Claim claim = new Claim(code, item, req.claimantName().trim(),
                req.claimantContact().trim(), req.proofDescription().trim());

        item.setStatus(ItemStatus.CLAIM_PENDING);

        return ClaimResponse.from(claimRepository.saveAndFlush(claim));
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> list(ClaimStatus status) {

        List<Claim> claims = status == null
                ? claimRepository.findAllByOrderByIdDesc()
                : claimRepository.findByStatusOrderByIdDesc(status);

        return claims.stream().map(ClaimResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ClaimResponse getByCode(String code) {
        return ClaimResponse.from(findEntity(code));
    }

    // Approve: claim APPROVED, item APPROVED.
    @Transactional
    public ClaimResponse approve(String code) {

        Claim claim = findPending(code);

        claim.approve();
        claim.getItem().setStatus(ItemStatus.APPROVED);

        return ClaimResponse.from(claim);
    }

    // Reject: claim REJECTED with a reason, item goes back to FOUND.
    @Transactional
    public ClaimResponse reject(String code, String reason) {

        if (reason == null || reason.isBlank()) {
            throw new BadRequestException("A rejection reason is required.");
        }

        Claim claim = findPending(code);

        claim.reject(reason.trim());
        claim.getItem().setStatus(ItemStatus.FOUND);

        return ClaimResponse.from(claim);
    }

    private Claim findEntity(String code) {
        return claimRepository.findByPublicCode(Codes.claim(code))
                .orElseThrow(() -> new NotFoundException("Claim not found."));
    }

    private Claim findPending(String code) {

        Claim claim = findEntity(code);

        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new ConflictException("Claim " + claim.getPublicCode()
                    + " is already " + claim.getStatus() + ".");
        }

        if (claim.getItem().getStatus() != ItemStatus.CLAIM_PENDING) {
            throw new ConflictException("Item " + claim.getItem().getPublicCode()
                    + " is not awaiting a claim decision (status: "
                    + claim.getItem().getStatus() + ").");
        }

        return claim;
    }
}
