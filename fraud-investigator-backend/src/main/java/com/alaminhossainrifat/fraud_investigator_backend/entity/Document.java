package com.alaminhossainrifat.fraud_investigator_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Claim claim;

    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    // Relative path where file is stored on server
    private String filePath;

    // Raw text output from OCR engine
    @Column(columnDefinition = "TEXT")
    private String extractedText;

    @Enumerated(EnumType.STRING)
    private OcrStatus ocrStatus;

    private LocalDateTime uploadedAt;

    @PrePersist
    protected void onCreate() {
        uploadedAt = LocalDateTime.now();
        ocrStatus = OcrStatus.PENDING;
    }

    public enum DocumentType {
        ACCIDENT_PHOTO, FIR, REPAIR_BILL, VEHICLE_INFO
    }

    public enum OcrStatus {
        PENDING, PROCESSING, COMPLETED, FAILED
    }
}