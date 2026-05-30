package com.alaminhossainrifat.fraud_investigator_backend.repository;

import com.alaminhossainrifat.fraud_investigator_backend.entity.ClaimHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ClaimHistoryRepository extends JpaRepository<ClaimHistory, Long> {
    Optional<ClaimHistory> findByUserId(Long userId);
}