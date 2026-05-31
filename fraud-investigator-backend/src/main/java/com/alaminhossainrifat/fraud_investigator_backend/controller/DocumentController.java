package com.alaminhossainrifat.fraud_investigator_backend.controller;

import com.alaminhossainrifat.fraud_investigator_backend.dto.ApiResponse;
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
    public ResponseEntity<ApiResponse<Document>> uploadDocument(
            @PathVariable Long claimId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentType") Document.DocumentType documentType) {
        return ResponseEntity.ok(
                ApiResponse.success(documentService.uploadDocument(claimId, file, documentType),
                        "Document uploaded successfully"));
    }

    @PostMapping("/{claimId}/documents/{documentId}/extract-text")
    public ResponseEntity<ApiResponse<Document>> extractText(
            @PathVariable Long claimId,
            @PathVariable Long documentId) {
        return ResponseEntity.ok(
                ApiResponse.success(ocrService.extractText(documentId), "Text extracted successfully"));
    }
}