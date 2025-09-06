package com.plantdoc.backend.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response model for ML prediction results
 * Used to return prediction data to the frontend
 */
public class PredictionResponse {

    private String diagnosisId;
    private String diseaseClass;
    private String diseaseName;
    private Double confidence;
    private String confidenceLevel; // HIGH, MEDIUM, LOW
    private String plantType;
    private List<PredictionOption> allPredictions;
    private Treatment treatment;
    private Boolean expertReviewRecommended;
    private String status;
    private LocalDateTime timestamp;

    // Inner class for individual prediction options
    public static class PredictionOption {
        private String className;
        private String diseaseName;
        private Double confidence;

        // Constructors
        public PredictionOption() {}

        public PredictionOption(String className, String diseaseName, Double confidence) {
            this.className = className;
            this.diseaseName = diseaseName;
            this.confidence = confidence;
        }

        // Getters and Setters
        public String getClassName() { return className; }
        public void setClassName(String className) { this.className = className; }

        public String getDiseaseName() { return diseaseName; }
        public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }
    }

    // Constructors
    public PredictionResponse() {
        this.timestamp = LocalDateTime.now();
        this.status = "SUCCESS";
    }

    public PredictionResponse(String diseaseClass, String diseaseName, Double confidence, String confidenceLevel) {
        this();
        this.diseaseClass = diseaseClass;
        this.diseaseName = diseaseName;
        this.confidence = confidence;
        this.confidenceLevel = confidenceLevel;
    }

    // Utility method to determine if expert review is recommended
    public void calculateExpertReviewRecommendation() {
        if (this.confidence != null) {
            // Recommend expert review if confidence is below 80%
            this.expertReviewRecommended = this.confidence < 0.8;
        } else {
            this.expertReviewRecommended = true; // Default to true if no confidence
        }
    }

    // Utility method to determine confidence level based on confidence score
    public void calculateConfidenceLevel() {
        if (this.confidence != null) {
            if (this.confidence >= 0.8) {
                this.confidenceLevel = "HIGH";
            } else if (this.confidence >= 0.6) {
                this.confidenceLevel = "MEDIUM";
            } else {
                this.confidenceLevel = "LOW";
            }
        } else {
            this.confidenceLevel = "UNKNOWN";
        }
    }

    // Getters and Setters
    public String getDiagnosisId() { return diagnosisId; }
    public void setDiagnosisId(String diagnosisId) { this.diagnosisId = diagnosisId; }

    public String getDiseaseClass() { return diseaseClass; }
    public void setDiseaseClass(String diseaseClass) { this.diseaseClass = diseaseClass; }

    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) {
        this.confidence = confidence;
        calculateConfidenceLevel(); // Auto-calculate level when confidence is set
        calculateExpertReviewRecommendation(); // Auto-calculate recommendation
    }

    public String getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(String confidenceLevel) { this.confidenceLevel = confidenceLevel; }

    public String getPlantType() { return plantType; }
    public void setPlantType(String plantType) { this.plantType = plantType; }

    public List<PredictionOption> getAllPredictions() { return allPredictions; }
    public void setAllPredictions(List<PredictionOption> allPredictions) { this.allPredictions = allPredictions; }

    public Treatment getTreatment() { return treatment; }
    public void setTreatment(Treatment treatment) { this.treatment = treatment; }

    public Boolean getExpertReviewRecommended() { return expertReviewRecommended; }
    public void setExpertReviewRecommended(Boolean expertReviewRecommended) { this.expertReviewRecommended = expertReviewRecommended; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}