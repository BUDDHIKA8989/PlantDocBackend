package com.plantdoc.backend.controller;

import com.plantdoc.backend.model.Diagnosis;
import com.plantdoc.backend.model.ExpertReview;
import com.plantdoc.backend.repository.DiagnosisRepository;
import com.plantdoc.backend.service.ExpertReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/expert-reviews")
@CrossOrigin(origins = "*")

public class ExpertReviewController {

    @Autowired
    private ExpertReviewService expertReviewService;

    @Autowired
    private DiagnosisRepository diagnosisRepository;

    // Get all diagnoses that need expert review
    @GetMapping("/pending-diagnoses")
    public ResponseEntity<Map<String, Object>> getPendingDiagnoses() {
        Map<String, Object> response = new HashMap<>();

        try {
            // Get diagnoses with low confidence or expert review requested
            List<Diagnosis> allDiagnoses = diagnosisRepository.findAll();
            List<Diagnosis> needsReview = allDiagnoses.stream()
                    .filter(d -> d.getPrediction() != null &&
                            (d.getPrediction().getConfidence() < 0.8 ||
                                    Boolean.TRUE.equals(d.getExpertReviewRequested())))
                    .collect(Collectors.toList());

            response.put("status", "success");
            response.put("diagnoses", needsReview);
            response.put("count", needsReview.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to load pending diagnoses");
            return ResponseEntity.internalServerError().body(response);
        }
    }



    // Request expert review for a diagnosis (called by farmer)
    @PostMapping("/request/{diagnosisId}")
    public ResponseEntity<Map<String, Object>> requestExpertReview(@PathVariable String diagnosisId) {
        Map<String, Object> response = new HashMap<>();

        try {
            Optional<Diagnosis> diagnosisOpt = diagnosisRepository.findById(diagnosisId);
            if (diagnosisOpt.isEmpty()) {
                response.put("status", "error");
                response.put("message", "Diagnosis not found");
                return ResponseEntity.notFound().build();
            }

            Diagnosis diagnosis = diagnosisOpt.get();
            diagnosis.setExpertReviewRequested(true);
            diagnosis.setStatus("EXPERT_REVIEW");
            diagnosis.setUpdatedAt(LocalDateTime.now());

            diagnosisRepository.save(diagnosis);

            response.put("status", "success");
            response.put("message", "Expert review requested successfully");
            response.put("diagnosis", diagnosis);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to request expert review");
            return ResponseEntity.internalServerError().body(response);
        }
    }



    @GetMapping("/farmer/{farmerId}")
    public ResponseEntity<Map<String, Object>> getReviewsByFarmer(@PathVariable String farmerId) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<ExpertReview> reviews = expertReviewService.getReviewsByFarmer(farmerId);
            response.put("status", "success");
            response.put("reviews", reviews);
            response.put("count", reviews.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to load farmer reviews");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/completed")
    public ResponseEntity<Map<String, Object>> getCompletedReviews() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<ExpertReview> reviews = expertReviewService.getCompletedReviews();

            // Enhance reviews with diagnosis data
            List<Map<String, Object>> enhancedReviews = new ArrayList<>();
            for (ExpertReview review : reviews) {
                Map<String, Object> reviewData = new HashMap<>();
                reviewData.put("id", review.getId());
                reviewData.put("diagnosisId", review.getDiagnosisId());
                reviewData.put("expertId", review.getExpertId());
                reviewData.put("farmerId", review.getFarmerId());
                reviewData.put("originalPrediction", review.getOriginalPrediction());
                reviewData.put("expertVerification", review.getExpertVerification());
                reviewData.put("feedback", review.getFeedback());
                reviewData.put("status", review.getStatus());
                reviewData.put("reviewTime", review.getReviewTime());
                reviewData.put("priority", review.getPriority());
                reviewData.put("createdAt", review.getCreatedAt());
                reviewData.put("completedAt", review.getCompletedAt());

                // Fetch diagnosis data to get image
                Optional<Diagnosis> diagnosisOpt = diagnosisRepository.findById(review.getDiagnosisId());
                if (diagnosisOpt.isPresent()) {
                    Diagnosis diagnosis = diagnosisOpt.get();
                    reviewData.put("imageUrl", diagnosis.getImageUrl());
                    reviewData.put("originalFileName", diagnosis.getOriginalFileName());
                    reviewData.put("plantType", diagnosis.getPlantType());
                }

                enhancedReviews.add(reviewData);
            }

            response.put("status", "success");
            response.put("reviews", enhancedReviews);
            response.put("count", enhancedReviews.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to load completed reviews");
            return ResponseEntity.internalServerError().body(response);
        }
    }



    // Submit expert review
    @PostMapping("/submit")
    public ResponseEntity<Map<String, Object>> submitExpertReview(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String diagnosisId = (String) request.get("diagnosisId");
            String expertId = (String) request.get("expertId");
            Boolean isCorrect = (Boolean) request.get("isCorrect");
            String correctedDiagnosis = (String) request.get("correctedDiagnosis");
            String expertConfidence = (String) request.get("expertConfidence");
            String notes = (String) request.get("notes");
            String feedbackToFarmer = (String) request.get("feedbackToFarmer");

            // Update the diagnosis
            Optional<Diagnosis> diagnosisOpt = diagnosisRepository.findById(diagnosisId);
            if (diagnosisOpt.isEmpty()) {
                response.put("status", "error");
                response.put("message", "Diagnosis not found");
                return ResponseEntity.notFound().build();
            }

            Diagnosis diagnosis = diagnosisOpt.get();

            // If expert provided correction, update the diagnosis
            if (!isCorrect && correctedDiagnosis != null && !correctedDiagnosis.isEmpty()) {
                diagnosis.getPrediction().setDiseaseClass(correctedDiagnosis);
                diagnosis.getPrediction().setDiseaseName(correctedDiagnosis.replace("_", " "));
                diagnosis.getPrediction().setConfidenceLevel(expertConfidence);
            }

            diagnosis.setStatus("COMPLETED");
            diagnosis.setUpdatedAt(LocalDateTime.now());
            diagnosisRepository.save(diagnosis);

            // Create expert review record
            ExpertReview review = new ExpertReview();
            review.setDiagnosisId(diagnosisId);
            review.setExpertId(expertId);
            review.setFarmerId(diagnosis.getUserId());

            // Set original prediction
            ExpertReview.OriginalPrediction originalPred = new ExpertReview.OriginalPrediction();
            originalPred.setDiseaseClass(diagnosis.getPrediction().getDiseaseClass());
            originalPred.setConfidence(diagnosis.getPrediction().getConfidence());
            review.setOriginalPrediction(originalPred);

            // Set expert verification
            ExpertReview.ExpertVerification verification = new ExpertReview.ExpertVerification();
            verification.setIsCorrect(isCorrect);
            verification.setCorrectedDiagnosis(correctedDiagnosis);
            verification.setConfidence(expertConfidence);
            verification.setNotes(notes);
            review.setExpertVerification(verification);

            // Set feedback
            ExpertReview.Feedback feedback = new ExpertReview.Feedback();
            feedback.setToFarmer(feedbackToFarmer);
            feedback.setToSystem("Expert review completed");
            review.setFeedback(feedback);

            review.setStatus("COMPLETED");
            review.setCompletedAt(LocalDateTime.now());

            expertReviewService.createReview(review);

            response.put("status", "success");
            response.put("message", "Expert review submitted successfully");
            response.put("review", review);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to submit expert review: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}