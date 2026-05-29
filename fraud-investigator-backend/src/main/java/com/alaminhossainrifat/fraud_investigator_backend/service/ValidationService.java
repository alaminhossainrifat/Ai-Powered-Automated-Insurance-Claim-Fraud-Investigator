package com.alaminhossainrifat.fraud_investigator_backend.service;

import com.alaminhossainrifat.fraud_investigator_backend.entity.Claim;
import com.alaminhossainrifat.fraud_investigator_backend.entity.Document;
import com.alaminhossainrifat.fraud_investigator_backend.entity.FraudFlag;
import com.alaminhossainrifat.fraud_investigator_backend.repository.ClaimRepository;
import com.alaminhossainrifat.fraud_investigator_backend.repository.DocumentRepository;
import com.alaminhossainrifat.fraud_investigator_backend.repository.FraudFlagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ValidationService {

    private final ClaimRepository claimRepository;
    private final DocumentRepository documentRepository;
    private final FraudFlagRepository fraudFlagRepository;

    // Bangladesh BIN format: exactly 9 digits
    private static final Pattern BIN_PATTERN = Pattern.compile("\\b\\d{9}\\b");

    // Suspicious repair cost threshold in BDT
    private static final double MAX_REPAIR_COST = 500000.0;

    // Amount pattern in text (e.g. "150000" or "1,50,000")
    private static final Pattern AMOUNT_PATTERN = Pattern.compile(
            "(?:BDT|TK|৳)?\\s*([\\d,]+(?:\\.\\d{1,2})?)");

    public List<FraudFlag> validateClaim(Long claimId) {

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + claimId));

        List<Document> documents = documentRepository.findByClaimId(claimId);
        List<FraudFlag> flags = new ArrayList<>();

        for (Document document : documents) {

            // Skip documents without extracted text
            if (document.getExtractedText() == null) continue;

            switch (document.getDocumentType()) {

                case REPAIR_BILL -> {
                    // Validate BIN number exists in repair bill
                    flags.addAll(validateBIN(document, claim));

                    // Check if repair cost is suspicious
                    flags.addAll(validateRepairCost(document, claim));
                }

                case FIR -> {
                    // Check date consistency between FIR and claim
                    flags.addAll(validateDateConsistency(document, claim));
                }

                case ACCIDENT_PHOTO -> {
                    // Check for duplicate image hash
                    flags.addAll(validateDuplicateImage(document, claim));
                }

                case VEHICLE_INFO -> {
                    // Validate vehicle number matches claim
                    flags.addAll(validateVehicleNumber(document, claim));
                }
            }
        }

        // Save all flags to DB
        return fraudFlagRepository.saveAll(flags);
    }

    // ---------- 1. BIN Validator ----------
    private List<FraudFlag> validateBIN(Document document, Claim claim) {
        List<FraudFlag> flags = new ArrayList<>();
        String text = document.getExtractedText();

        boolean binFound = BIN_PATTERN.matcher(text).find();

        if (!binFound) {
            flags.add(FraudFlag.builder()
                    .claim(claim)
                    .flagType("BIN_NOT_FOUND")
                    .description("No valid Bangladesh BIN number (9-digit) found in repair bill.")
                    .severity(FraudFlag.Severity.HIGH)
                    .build());
        }

        return flags;
    }

    // ---------- 2. Repair Cost Validator ----------
    private List<FraudFlag> validateRepairCost(Document document, Claim claim) {
        List<FraudFlag> flags = new ArrayList<>();
        String text = document.getExtractedText();

        var matcher = AMOUNT_PATTERN.matcher(text);
        while (matcher.find()) {
            String amountStr = matcher.group(1).replaceAll(",", "");
            try {
                double amount = Double.parseDouble(amountStr);
                if (amount > MAX_REPAIR_COST) {
                    flags.add(FraudFlag.builder()
                            .claim(claim)
                            .flagType("SUSPICIOUS_REPAIR_COST")
                            .description("Repair cost " + amount +
                                    " BDT exceeds threshold of " + MAX_REPAIR_COST + " BDT.")
                            .severity(FraudFlag.Severity.HIGH)
                            .build());
                    break;
                }
            } catch (NumberFormatException ignored) {}
        }

        return flags;
    }

    // ---------- 3. Date Consistency Validator ----------
    private List<FraudFlag> validateDateConsistency(Document document, Claim claim) {
        List<FraudFlag> flags = new ArrayList<>();
        String text = document.getExtractedText().toLowerCase();

        // Extract year from FIR text
        var yearPattern = Pattern.compile("20\\d{2}");
        var matcher = yearPattern.matcher(text);

        if (matcher.find()) {
            int firYear = Integer.parseInt(matcher.group());
            int claimYear = claim.getAccidentDate().getYear();

            if (firYear != claimYear) {
                flags.add(FraudFlag.builder()
                        .claim(claim)
                        .flagType("DATE_MISMATCH")
                        .description("FIR year (" + firYear +
                                ") does not match claim accident year (" + claimYear + ").")
                        .severity(FraudFlag.Severity.MEDIUM)
                        .build());
            }
        }

        return flags;
    }

    // ---------- 4. Duplicate Image Detector ----------
    private List<FraudFlag> validateDuplicateImage(Document document, Claim claim) {
        List<FraudFlag> flags = new ArrayList<>();

        // Find all documents with same file path hash (same file uploaded again)
        List<Document> allDocs = documentRepository.findByFilePath(document.getFilePath());

        // If more than one document has same filePath → duplicate
        if (allDocs.size() > 1) {
            flags.add(FraudFlag.builder()
                    .claim(claim)
                    .flagType("DUPLICATE_IMAGE")
                    .description("This image has been used in another claim previously.")
                    .severity(FraudFlag.Severity.HIGH)
                    .build());
        }

        return flags;
    }

    // ---------- 5. Vehicle Number Validator ----------
    private List<FraudFlag> validateVehicleNumber(Document document, Claim claim) {
        List<FraudFlag> flags = new ArrayList<>();
        String text = document.getExtractedText();
        String claimVehicleNumber = claim.getVehicleNumber();

        // Check if vehicle number from claim appears in document
        if (claimVehicleNumber != null &&
                !text.toLowerCase().contains(claimVehicleNumber.toLowerCase())) {
            flags.add(FraudFlag.builder()
                    .claim(claim)
                    .flagType("VEHICLE_NUMBER_MISMATCH")
                    .description("Vehicle number " + claimVehicleNumber +
                            " not found in vehicle info document.")
                    .severity(FraudFlag.Severity.HIGH)
                    .build());
        }

        return flags;
    }
}