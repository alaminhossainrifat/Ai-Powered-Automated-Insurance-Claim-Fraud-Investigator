package com.alaminhossainrifat.fraud_investigator_backend.repository;

import com.alaminhossainrifat.fraud_investigator_backend.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    // Find documents by file path (duplicate detection)
    List<Document> findByFilePath(String filePath);

    // Find all documents for a claim
    List<Document> findByClaimId(Long claimId);
}