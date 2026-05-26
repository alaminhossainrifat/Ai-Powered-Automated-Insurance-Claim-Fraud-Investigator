package com.alaminhossainrifat.fraud_investigator_backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "claim_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Total number of claims ever submitted
    private Integer previousClaimsCount;

    // Number of claims flagged as fraudulent
    private Integer previousFraudCount;
}