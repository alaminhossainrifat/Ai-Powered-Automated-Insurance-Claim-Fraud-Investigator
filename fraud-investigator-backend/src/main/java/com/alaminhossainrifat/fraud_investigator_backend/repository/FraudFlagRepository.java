package com.alaminhossainrifat.fraud_investigator_backend.repository;

import com.alaminhossainrifat.fraud_investigator_backend.entity.FraudFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FraudFlagRepository extends JpaRepository<FraudFlag, Long> {

    // Get all flags for a specific claim
    List<FraudFlag> findByClaimId(Long claimId);
}