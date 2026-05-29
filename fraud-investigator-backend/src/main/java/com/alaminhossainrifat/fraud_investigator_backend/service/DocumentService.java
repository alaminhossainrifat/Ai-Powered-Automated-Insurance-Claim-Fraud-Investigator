package com.alaminhossainrifat.fraud_investigator_backend.service;

import com.alaminhossainrifat.fraud_investigator_backend.entity.Claim;
import com.alaminhossainrifat.fraud_investigator_backend.entity.Document;
import com.alaminhossainrifat.fraud_investigator_backend.repository.ClaimRepository;
import com.alaminhossainrifat.fraud_investigator_backend.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ClaimRepository claimRepository;
    private final FileStorageService fileStorageService;

    public Document uploadDocument(Long claimId,
                                   MultipartFile file,
                                   Document.DocumentType documentType) {

        // Find claim or throw
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + claimId));

        // Store file on disk, get filename back
        String filename = fileStorageService.storeFile(file);

        // Save document record in DB
        Document document = Document.builder()
                .claim(claim)
                .documentType(documentType)
                .filePath(filename)
                .ocrStatus(Document.OcrStatus.PENDING)
                .build();

        return documentRepository.save(document);
    }
}