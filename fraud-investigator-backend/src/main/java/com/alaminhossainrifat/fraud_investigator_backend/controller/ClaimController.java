package com.alaminhossainrifat.fraud_investigator_backend.controller;

import com.alaminhossainrifat.fraud_investigator_backend.dto.ClaimRequest;
import com.alaminhossainrifat.fraud_investigator_backend.entity.Claim;
import com.alaminhossainrifat.fraud_investigator_backend.security.ClaimService;
import com.alaminhossainrifat.fraud_investigator_backend.service.FraudScoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;
    private final FraudScoreService fraudScoreService;

    // Any authenticated user can create a claim
    @PostMapping
    public ResponseEntity<Claim> createClaim(@Valid @RequestBody ClaimRequest request) {
        return ResponseEntity.ok(claimService.createClaim(request));
    }

    // Get single claim
    @GetMapping("/{id}")
    public ResponseEntity<Claim> getClaim(@PathVariable Long id) {
        return ResponseEntity.ok(claimService.getClaimById(id));
    }

    // Admin only — get all claims
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Claim>> getAllClaims() {
        return ResponseEntity.ok(claimService.getAllClaims());
    }

    // Get current user's claims
    @GetMapping("/my-claims")
    public ResponseEntity<List<Claim>> getMyClaims() {
        return ResponseEntity.ok(claimService.getMyclaims());
    }

    // Admin/Investigator only — update status
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'INVESTIGATOR')")
    public ResponseEntity<Claim> updateStatus(
            @PathVariable Long id,
            @RequestParam Claim.ClaimStatus status) {
        return ResponseEntity.ok(claimService.updateClaimStatus(id, status));
    }

    // Get full fraud report
    @GetMapping("/{id}/report")
    public ResponseEntity<Map<String, Object>> getFraudReport(@PathVariable Long id) {
        return ResponseEntity.ok(claimService.getFraudReport(id));
    }

    // Analyze fraud score using AI
    @PostMapping("/{claimId}/analyze")
    public ResponseEntity<Claim> analyzeFraud(@PathVariable Long claimId) {
        return ResponseEntity.ok(fraudScoreService.analyzeFraud(claimId));
    }
}