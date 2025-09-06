package com.plantdoc.backend.repository;

import com.plantdoc.backend.model.Diagnosis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository


public interface DiagnosisRepository extends MongoRepository<Diagnosis, String> {
    List<Diagnosis> findByUserId(String userId);
    List<Diagnosis> findByStatus(String status);
    List<Diagnosis> findByExpertReviewRequested(Boolean expertReviewRequested);
    List<Diagnosis> findByUserIdOrderByCreatedAtDesc(String userId);
    List<Diagnosis> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
}

