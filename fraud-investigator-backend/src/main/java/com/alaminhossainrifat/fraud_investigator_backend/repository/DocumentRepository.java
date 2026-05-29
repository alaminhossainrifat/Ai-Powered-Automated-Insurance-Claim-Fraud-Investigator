package com.alaminhossainrifat.fraud_investigator_backend.repository;

import com.alaminhossainrifat.fraud_investigator_backend.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
}