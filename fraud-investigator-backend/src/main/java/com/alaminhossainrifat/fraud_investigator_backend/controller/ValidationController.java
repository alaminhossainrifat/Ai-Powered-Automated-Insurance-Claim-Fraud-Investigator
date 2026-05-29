package com.alaminhossainrifat.fraud_investigator_backend.controller;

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
    public ResponseEntity<List<FraudFlag>> validateClaim(@PathVariable Long claimId) {
        List<FraudFlag> flags = validationService.validateClaim(claimId);
        return ResponseEntity.ok(flags);
    }
}