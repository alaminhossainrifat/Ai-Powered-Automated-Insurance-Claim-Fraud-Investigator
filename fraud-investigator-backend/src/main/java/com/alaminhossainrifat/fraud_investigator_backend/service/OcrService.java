package com.alaminhossainrifat.fraud_investigator_backend.service;

import com.alaminhossainrifat.fraud_investigator_backend.entity.Document;
import com.alaminhossainrifat.fraud_investigator_backend.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.nio.file.Paths;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OcrService {

    private final DocumentRepository documentRepository;
    private final RestTemplate restTemplate;

    @Value("${ocr.api.key}")
    private String ocrApiKey;

    @Value("${ocr.api.url}")
    private String ocrApiUrl;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public Document extractText(Long documentId) {

        // Find document or throw
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Document not found: " + documentId));

        // Mark as processing
        document.setOcrStatus(Document.OcrStatus.PROCESSING);
        documentRepository.save(document);

        try {
            // Build multipart request to OCR.space
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            // Get file from disk
            String filePath = Paths.get(uploadDir, document.getFilePath()).toString();
            FileSystemResource fileResource = new FileSystemResource(filePath);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", fileResource);
            body.add("apikey", ocrApiKey);
            body.add("language", "eng");
            body.add("isOverlayRequired", "false");

            HttpEntity<MultiValueMap<String, Object>> requestEntity =
                    new HttpEntity<>(body, headers);

            // Call OCR.space API
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    ocrApiUrl, requestEntity, Map.class);

            // Parse response
            String extractedText = parseOcrResponse(response.getBody());

            // Save extracted text
            document.setExtractedText(extractedText);
            document.setOcrStatus(Document.OcrStatus.COMPLETED);

        } catch (Exception e) {
            document.setOcrStatus(Document.OcrStatus.FAILED);
        }

        return documentRepository.save(document);
    }

    @SuppressWarnings("unchecked")
    private String parseOcrResponse(Map responseBody) {
        try {
            // OCR.space response structure:
            // { "ParsedResults": [{ "ParsedText": "extracted text here" }] }
            var parsedResults = (java.util.List<Map<String, Object>>) responseBody.get("ParsedResults");
            if (parsedResults != null && !parsedResults.isEmpty()) {
                return (String) parsedResults.get(0).get("ParsedText");
            }
        } catch (Exception e) {
            return "Failed to parse OCR response";
        }
        return "";
    }
}
