package com.alaminhossainrifat.fraud_investigator_backend.controller;

import com.alaminhossainrifat.fraud_investigator_backend.dto.ApiResponse;
import com.alaminhossainrifat.fraud_investigator_backend.dto.ClaimRequest;
import com.alaminhossainrifat.fraud_investigator_backend.entity.Claim;
import com.alaminhossainrifat.fraud_investigator_backend.service.ClaimService;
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
    public ResponseEntity<ApiResponse<Claim>> createClaim(
            @Valid @RequestBody ClaimRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success(claimService.createClaim(request), "Claim created successfully"));
    }

    // Get single claim
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Claim>> getClaim(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success(claimService.getClaimById(id), "Claim fetched successfully"));
    }

    // Admin only — get all claims
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Claim>>> getAllClaims() {
        return ResponseEntity.ok(
                ApiResponse.success(claimService.getAllClaims(), "All claims fetched successfully"));
    }

    // Get current user's claims
    @GetMapping("/my-claims")
    public ResponseEntity<ApiResponse<List<Claim>>> getMyClaims() {
        return ResponseEntity.ok(
                ApiResponse.success(claimService.getMyclaims(), "My claims fetched successfully"));
    }

    // Admin/Investigator only — update status
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'INVESTIGATOR')")
    public ResponseEntity<ApiResponse<Claim>> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Claim.ClaimStatus status = Claim.ClaimStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(
                ApiResponse.success(claimService.updateClaimStatus(id, status), "Status updated successfully"));
    }

    // Get full fraud report
    @GetMapping("/{id}/report")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getFraudReport(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success(claimService.getFraudReport(id), "Fraud report fetched successfully"));
    }

    // Analyze fraud score using AI
    @PostMapping("/{claimId}/analyze")
    public ResponseEntity<ApiResponse<Claim>> analyzeFraud(@PathVariable Long claimId) {
        return ResponseEntity.ok(
                ApiResponse.success(fraudScoreService.analyzeFraud(claimId), "Fraud analysis completed"));
    }
}