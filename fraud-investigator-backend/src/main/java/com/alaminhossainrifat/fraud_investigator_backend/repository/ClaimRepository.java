package com.alaminhossainrifat.fraud_investigator_backend.repository;

import com.alaminhossainrifat.fraud_investigator_backend.entity.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {
}