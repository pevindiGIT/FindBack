package com.findback.controller;

import com.findback.dto.ClaimRequest;
import com.findback.dto.ClaimResponse;
import com.findback.dto.RejectClaimRequest;
import com.findback.entity.ClaimStatus;
import com.findback.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping("/claims")
    public ResponseEntity<ClaimResponse> submit(
            @Valid @RequestBody ClaimRequest request) {

        ClaimResponse created = claimService.submit(request);

        return ResponseEntity.created(
                URI.create("/api/admin/claims/" + created.code())).body(created);
    }

    // Management endpoints live under /api/admin so the auth phase can
    // protect them with a single rule.
    @GetMapping("/admin/claims")
    public List<ClaimResponse> list(
            @RequestParam(required = false) ClaimStatus status) {
        return claimService.list(status);
    }

    @GetMapping("/admin/claims/{code}")
    public ClaimResponse get(@PathVariable String code) {
        return claimService.getByCode(code);
    }

    @PostMapping("/admin/claims/{code}/approve")
    public ClaimResponse approve(@PathVariable String code) {
        return claimService.approve(code);
    }

    @PostMapping("/admin/claims/{code}/reject")
    public ClaimResponse reject(@PathVariable String code,
                                @Valid @RequestBody RejectClaimRequest request) {
        return claimService.reject(code, request.reason());
    }
}
