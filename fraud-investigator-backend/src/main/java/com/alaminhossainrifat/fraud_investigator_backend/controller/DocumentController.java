package com.alaminhossainrifat.fraud_investigator_backend.controller;

import com.alaminhossainrifat.fraud_investigator_backend.entity.Document;
import com.alaminhossainrifat.fraud_investigator_backend.service.DocumentService;
import com.alaminhossainrifat.fraud_investigator_backend.service.OcrService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final OcrService ocrService;

    @PostMapping("/{claimId}/documents/upload")
    public ResponseEntity<Document> uploadDocument(
            @PathVariable Long claimId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentType") Document.DocumentType documentType) {

        Document saved = documentService.uploadDocument(claimId, file, documentType);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/{claimId}/documents/{documentId}/extract-text")
    public ResponseEntity<Document> extractText(
            @PathVariable Long claimId,
            @PathVariable Long documentId) {
        Document document = ocrService.extractText(documentId);
        return ResponseEntity.ok(document);
    }
}