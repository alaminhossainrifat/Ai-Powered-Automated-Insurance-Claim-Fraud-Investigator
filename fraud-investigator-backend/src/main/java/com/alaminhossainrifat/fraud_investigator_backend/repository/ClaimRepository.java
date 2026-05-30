package com.alaminhossainrifat.fraud_investigator_backend.repository;

import com.alaminhossainrifat.fraud_investigator_backend.entity.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {

    // Get all claims for a specific user
    List<Claim> findByUserId(Long userId);
}