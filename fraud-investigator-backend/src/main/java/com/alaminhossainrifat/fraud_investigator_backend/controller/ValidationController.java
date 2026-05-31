package com.alaminhossainrifat.fraud_investigator_backend.controller;

import com.alaminhossainrifat.fraud_investigator_backend.dto.ApiResponse;
import com.alaminhossainrifat.fraud_investigator_backend.entity.FraudFlag;
import com.alaminhossainrifat.fraud_investigator_backend.service.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ValidationController {

    private final ValidationService validationService;

    @PostMapping("/{claimId}/validate")
    public ResponseEntity<ApiResponse<List<FraudFlag>>> validateClaim(
            @PathVariable Long claimId) {
        return ResponseEntity.ok(
                ApiResponse.success(validationService.validateClaim(claimId),
                        "Validation completed successfully"));
    }
}