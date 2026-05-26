package com.alaminhossainrifat.fraud_investigator_backend.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "fraud_flags")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FraudFlag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false)
    private Claim claim;

    // e.g. "DUPLICATE_IMAGE", "GST_INVALID", "LOCATION_MISMATCH"
    private String flagType;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private Severity severity;

    public enum Severity {
        HIGH, MEDIUM, LOW
    }
}