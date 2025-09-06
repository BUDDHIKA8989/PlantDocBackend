package com.plantdoc.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "expert_reviews")
public class ExpertReview {

    @Id
    private String id;

    private String diagnosisId;
    private String expertId;
    private String farmerId;
    private OriginalPrediction originalPrediction;
    private ExpertVerification expertVerification;
    private Feedback feedback;
    private String status; // PENDING, IN_REVIEW, COMPLETED
    private Integer reviewTime; // seconds
    private String priority; // LOW, NORMAL, HIGH, URGENT
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    // Inner classes
    public static class OriginalPrediction {
        private String diseaseClass;
        private Double confidence;

        // Constructors, getters, setters...
        public OriginalPrediction() {}

        public String getDiseaseClass() { return diseaseClass; }
        public void setDiseaseClass(String diseaseClass) { this.diseaseClass = diseaseClass; }

        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }
    }

    public static class ExpertVerification {
        private Boolean isCorrect;
        private String correctedDiagnosis;
        private String confidence;
        private String notes;

        public ExpertVerification() {}

        public Boolean getIsCorrect() { return isCorrect; }
        public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }

        public String getCorrectedDiagnosis() { return correctedDiagnosis; }
        public void setCorrectedDiagnosis(String correctedDiagnosis) { this.correctedDiagnosis = correctedDiagnosis; }

        public String getConfidence() { return confidence; }
        public void setConfidence(String confidence) { this.confidence = confidence; }

        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class Feedback {
        private String toFarmer;
        private String toSystem;

        public Feedback() {}

        public String getToFarmer() { return toFarmer; }
        public void setToFarmer(String toFarmer) { this.toFarmer = toFarmer; }

        public String getToSystem() { return toSystem; }
        public void setToSystem(String toSystem) { this.toSystem = toSystem; }
    }

    // Constructors
    public ExpertReview() {
        this.createdAt = LocalDateTime.now();
        this.status = "PENDING";
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDiagnosisId() { return diagnosisId; }
    public void setDiagnosisId(String diagnosisId) { this.diagnosisId = diagnosisId; }

    public String getExpertId() { return expertId; }
    public void setExpertId(String expertId) { this.expertId = expertId; }

    public String getFarmerId() { return farmerId; }
    public void setFarmerId(String farmerId) { this.farmerId = farmerId; }

    public OriginalPrediction getOriginalPrediction() { return originalPrediction; }
    public void setOriginalPrediction(OriginalPrediction originalPrediction) { this.originalPrediction = originalPrediction; }

    public ExpertVerification getExpertVerification() { return expertVerification; }
    public void setExpertVerification(ExpertVerification expertVerification) { this.expertVerification = expertVerification; }

    public Feedback getFeedback() { return feedback; }
    public void setFeedback(Feedback feedback) { this.feedback = feedback; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getReviewTime() { return reviewTime; }
    public void setReviewTime(Integer reviewTime) { this.reviewTime = reviewTime; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}