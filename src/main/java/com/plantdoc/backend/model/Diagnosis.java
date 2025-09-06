package com.plantdoc.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "diagnoses")
public class Diagnosis {

    @Id
    private String id;

    private String userId;
    private String imageUrl;
    private String originalFileName;
    private Prediction prediction;
    private String plantType;
    private Boolean expertReviewRequested = false;
    private String expertReviewId;
    private String treatmentId;
    private String status;
    private Location location;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Inner class for prediction results
    public static class Prediction {
        private String diseaseClass;
        private String diseaseName;
        private Double confidence;
        private String confidenceLevel; // HIGH, MEDIUM, LOW
        private List<PredictionOption> allPredictions;

        // Constructors
        public Prediction() {}

        public Prediction(String diseaseClass, String diseaseName, Double confidence, String confidenceLevel) {
            this.diseaseClass = diseaseClass;
            this.diseaseName = diseaseName;
            this.confidence = confidence;
            this.confidenceLevel = confidenceLevel;
        }

        // Getters and Setters
        public String getDiseaseClass() { return diseaseClass; }
        public void setDiseaseClass(String diseaseClass) { this.diseaseClass = diseaseClass; }

        public String getDiseaseName() { return diseaseName; }
        public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }

        public String getConfidenceLevel() { return confidenceLevel; }
        public void setConfidenceLevel(String confidenceLevel) { this.confidenceLevel = confidenceLevel; }

        public List<PredictionOption> getAllPredictions() { return allPredictions; }
        public void setAllPredictions(List<PredictionOption> allPredictions) { this.allPredictions = allPredictions; }
    }

    // Inner class for individual prediction options
    public static class PredictionOption {
        private String className;
        private Double confidence;

        // Constructors
        public PredictionOption() {}

        public PredictionOption(String className, Double confidence) {
            this.className = className;
            this.confidence = confidence;
        }

        // Getters and Setters
        public String getClassName() { return className; }
        public void setClassName(String className) { this.className = className; }

        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }
    }

    // Inner class for location
    public static class Location {
        private String country;
        private Coordinates coordinates;

        public static class Coordinates {
            private Double lat;
            private Double lng;

            // Constructors
            public Coordinates() {}

            public Coordinates(Double lat, Double lng) {
                this.lat = lat;
                this.lng = lng;
            }

            // Getters and Setters
            public Double getLat() { return lat; }
            public void setLat(Double lat) { this.lat = lat; }

            public Double getLng() { return lng; }
            public void setLng(Double lng) { this.lng = lng; }
        }

        // Constructors
        public Location() {}

        public Location(String country, Coordinates coordinates) {
            this.country = country;
            this.coordinates = coordinates;
        }

        // Getters and Setters
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }

        public Coordinates getCoordinates() { return coordinates; }
        public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }
    }

    // Constructors
    public Diagnosis() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = "PROCESSING";
    }

    public Diagnosis(String userId, String imageUrl, String originalFileName) {
        this();
        this.userId = userId;
        this.imageUrl = imageUrl;
        this.originalFileName = originalFileName;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }

    public Prediction getPrediction() { return prediction; }
    public void setPrediction(Prediction prediction) { this.prediction = prediction; }

    public String getPlantType() { return plantType; }
    public void setPlantType(String plantType) { this.plantType = plantType; }

    public Boolean getExpertReviewRequested() { return expertReviewRequested; }
    public void setExpertReviewRequested(Boolean expertReviewRequested) { this.expertReviewRequested = expertReviewRequested; }

    public String getExpertReviewId() { return expertReviewId; }
    public void setExpertReviewId(String expertReviewId) { this.expertReviewId = expertReviewId; }

    public String getTreatmentId() { return treatmentId; }
    public void setTreatmentId(String treatmentId) { this.treatmentId = treatmentId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}