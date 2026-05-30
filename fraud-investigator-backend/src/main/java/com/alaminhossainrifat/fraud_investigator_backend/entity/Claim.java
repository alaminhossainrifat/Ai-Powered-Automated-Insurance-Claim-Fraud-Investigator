package com.alaminhossainrifat.fraud_investigator_backend.entity;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "claims")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User user;

    @Column(nullable = false)
    private String vehicleNumber;

    // AI reasoning for fraud score
    @Column(columnDefinition = "TEXT")
    private String fraudReasoning;

    private String chassisNumber;
    private LocalDate accidentDate;
    private String accidentLocation;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status;

    // AI-generated fraud score 0-100
    private Integer fraudScore;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        status = ClaimStatus.PENDING;
    }

    public enum ClaimStatus {
        PENDING, APPROVED, REJECTED, REVIEW
    }
}