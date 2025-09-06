package com.plantdoc.backend.repository;

import com.plantdoc.backend.model.ExpertReview;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpertReviewRepository extends MongoRepository<ExpertReview, String> {
    List<ExpertReview> findByStatus(String status);
    List<ExpertReview> findByExpertId(String expertId);
    List<ExpertReview> findByFarmerId(String farmerId);
    List<ExpertReview> findByDiagnosisId(String diagnosisId);
    List<ExpertReview> findByStatusOrderByCreatedAtAsc(String status);
}