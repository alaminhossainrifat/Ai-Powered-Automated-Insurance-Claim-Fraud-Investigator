package com.alaminhossainrifat.fraud_investigator_backend.service;

import com.alaminhossainrifat.fraud_investigator_backend.dto.ClaimRequest;
import com.alaminhossainrifat.fraud_investigator_backend.entity.Claim;
import com.alaminhossainrifat.fraud_investigator_backend.entity.FraudFlag;
import com.alaminhossainrifat.fraud_investigator_backend.entity.User;
import com.alaminhossainrifat.fraud_investigator_backend.repository.ClaimRepository;
import com.alaminhossainrifat.fraud_investigator_backend.repository.FraudFlagRepository;
import com.alaminhossainrifat.fraud_investigator_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;
    private final FraudFlagRepository fraudFlagRepository;
    private final EmailService emailService;


    // Create new claim for currently logged-in user
    public Claim createClaim(ClaimRequest request) {

        // Get current logged-in user from Security Context
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Claim claim = Claim.builder()
                .user(user)
                .vehicleNumber(request.getVehicleNumber())
                .chassisNumber(request.getChassisNumber())
                .accidentDate(request.getAccidentDate())
                .accidentLocation(request.getAccidentLocation())
                .build();

        Claim saved = claimRepository.save(claim);

        // Send confirmation email
        emailService.sendClaimSubmittedEmail(saved);

        return saved;

//        return claimRepository.save(claim);
    }

    // Get single claim by id
    public Claim getClaimById(Long claimId) {
        return claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + claimId));
    }

    // Get all claims (ADMIN only)
    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    // Get claims for current logged-in user
    public List<Claim> getMyclaims() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return claimRepository.findByUserId(user.getId());
    }

    // Update claim status (ADMIN/INVESTIGATOR only)
    public Claim updateClaimStatus(Long claimId, Claim.ClaimStatus status) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + claimId));

        claim.setStatus(status);

        Claim updated = claimRepository.save(claim);

        // Send status update email
        emailService.sendClaimStatusUpdateEmail(updated);

        return updated;
//        return claimRepository.save(claim);
    }

    // Get full fraud report for a claim
    public java.util.Map<String, Object> getFraudReport(Long claimId) {
        Claim claim = getClaimById(claimId);
        List<FraudFlag> flags = fraudFlagRepository.findByClaimId(claimId);

        // Determine recommendation based on fraud score and flags
        String recommendation;
        long highFlags = flags.stream()
                .filter(f -> f.getSeverity() == FraudFlag.Severity.HIGH)
                .count();

        if (highFlags >= 2) {
            recommendation = "REJECT";
        } else if (highFlags == 1 || !flags.isEmpty()) {
            recommendation = "MANUAL_REVIEW";
        } else {
            recommendation = "APPROVE";
        }

        return java.util.Map.of(
                "claim", claim,
                "fraudFlags", flags,
                "totalFlags", flags.size(),
                "highSeverityFlags", highFlags,
                "recommendation", recommendation
        );
    }
}