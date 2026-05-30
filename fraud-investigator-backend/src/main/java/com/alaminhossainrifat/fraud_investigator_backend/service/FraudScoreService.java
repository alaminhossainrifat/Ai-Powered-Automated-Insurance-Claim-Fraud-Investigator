package com.alaminhossainrifat.fraud_investigator_backend.service;

import com.alaminhossainrifat.fraud_investigator_backend.entity.Claim;
import com.alaminhossainrifat.fraud_investigator_backend.entity.FraudFlag;
import com.alaminhossainrifat.fraud_investigator_backend.repository.ClaimRepository;
import com.alaminhossainrifat.fraud_investigator_backend.repository.ClaimHistoryRepository;
import com.alaminhossainrifat.fraud_investigator_backend.repository.FraudFlagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FraudScoreService {

    private final ClaimRepository claimRepository;
    private final FraudFlagRepository fraudFlagRepository;
    private final ClaimHistoryRepository claimHistoryRepository;
    private final RestTemplate restTemplate;

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Value("${openrouter.api.url}")
    private String apiUrl;

    @Value("${openrouter.model}")
    private String model;

    public Claim analyzeFraud(Long claimId) {

        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + claimId));

        // Collect all fraud flags for this claim
        List<FraudFlag> flags = fraudFlagRepository.findByClaimId(claimId);

        // Get user claim history
        var history = claimHistoryRepository.findByUserId(claim.getUser().getId());
        int previousClaims = history.map(h -> h.getPreviousClaimsCount()).orElse(0);
        int previousFrauds = history.map(h -> h.getPreviousFraudCount()).orElse(0);

        // Build prompt
        String prompt = buildPrompt(claim, flags, previousClaims, previousFrauds);

        // Get score AND reasoning
        Map<String, Object> aiResult = callAiApi(prompt);
        Integer score = (Integer) aiResult.get("score");
        String reasoning = (String) aiResult.get("reasoning");

        // Save both
        claim.setFraudScore(score);
        claim.setFraudReasoning(reasoning);
        return claimRepository.save(claim);
    }

    private String buildPrompt(Claim claim, List<FraudFlag> flags,
                               int previousClaims, int previousFrauds) {
        StringBuilder sb = new StringBuilder();

        sb.append("You are an insurance fraud detection expert. ");
        sb.append("Analyze the following claim and return ONLY a JSON object.\n\n");

        sb.append("CLAIM DETAILS:\n");
        sb.append("Vehicle: ").append(claim.getVehicleNumber()).append("\n");
        sb.append("Accident Date: ").append(claim.getAccidentDate()).append("\n");
        sb.append("Location: ").append(claim.getAccidentLocation()).append("\n\n");

        sb.append("FRAUD FLAGS DETECTED:\n");
        if (flags.isEmpty()) {
            sb.append("None\n");
        } else {
            for (FraudFlag flag : flags) {
                sb.append("- [").append(flag.getSeverity()).append("] ")
                        .append(flag.getFlagType()).append(": ")
                        .append(flag.getDescription()).append("\n");
            }
        }

        sb.append("\nUSER HISTORY:\n");
        sb.append("Previous Claims: ").append(previousClaims).append("\n");
        sb.append("Previous Frauds: ").append(previousFrauds).append("\n\n");

        sb.append("Based on this information, respond ONLY with this JSON:\n");
        sb.append("{\n");
        sb.append("  \"fraud_score\": <number 0-100>,\n");
        sb.append("  \"reasoning\": \"<brief explanation>\"\n");
        sb.append("}\n");
        sb.append("Higher score = higher fraud probability. No extra text.");

        return sb.toString();
    }

    //    @SuppressWarnings("unchecked")
    @SuppressWarnings("unchecked")
    private Map<String, Object> callAiApi(String prompt) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "user", "content", prompt)
                    )
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    apiUrl, entity, Map.class);

            var choices = (List<Map<String, Object>>) response.getBody().get("choices");
            String rawContent = (String) ((Map<String, Object>)
                    choices.get(0).get("message")).get("content");

            System.out.println("=== AI RAW RESPONSE ===");
            System.out.println(rawContent);
            System.out.println("=======================");

            String cleaned = rawContent.trim();
            if (cleaned.startsWith("```")) {
                cleaned = cleaned.replaceAll("```json|```", "").trim();
            }

            var objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
            var jsonNode = objectMapper.readTree(cleaned);

            int score = jsonNode.get("fraud_score").asInt();
            String reasoning = jsonNode.has("reasoning")
                    ? jsonNode.get("reasoning").asText()
                    : "No reasoning provided";

            return Map.of("score", score, "reasoning", reasoning);

        } catch (Exception e) {
            System.err.println("AI API Error: " + e.getMessage());
            e.printStackTrace();
            return Map.of("score", 50, "reasoning", "AI analysis failed, fallback score applied");
        }
    }

    private Integer calculateFallbackScore() {
        // Fallback: return 50 if AI call fails
        return 50;
    }
}