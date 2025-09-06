package com.plantdoc.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "treatments")
public class Treatment {

    @Id
    private String id;

    @Indexed(unique = true)
    private String diseaseClass;

    private String diseaseName;
    private String plantType; // TOMATO, POTATO, PEPPER
    private String description;
    private List<String> symptoms;
    private List<String> causes;
    private TreatmentOptions treatments;
    private String severity; // LOW, MODERATE, HIGH, CRITICAL
    private String timeToTreat;
    private String recoveryTime;
    private List<String> images;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy; // Expert user ID who created this treatment

    // Inner class for treatment options
    public static class TreatmentOptions {
        private List<String> immediate;
        private List<String> preventive;
        private List<String> organic;
        private List<String> chemical;

        // Constructors
        public TreatmentOptions() {}

        // Getters and Setters
        public List<String> getImmediate() { return immediate; }
        public void setImmediate(List<String> immediate) { this.immediate = immediate; }

        public List<String> getPreventive() { return preventive; }
        public void setPreventive(List<String> preventive) { this.preventive = preventive; }

        public List<String> getOrganic() { return organic; }
        public void setOrganic(List<String> organic) { this.organic = organic; }

        public List<String> getChemical() { return chemical; }
        public void setChemical(List<String> chemical) { this.chemical = chemical; }
    }

    // Constructors
    public Treatment() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Treatment(String diseaseClass, String diseaseName, String plantType) {
        this();
        this.diseaseClass = diseaseClass;
        this.diseaseName = diseaseName;
        this.plantType = plantType;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDiseaseClass() { return diseaseClass; }
    public void setDiseaseClass(String diseaseClass) { this.diseaseClass = diseaseClass; }

    public String getDiseaseName() { return diseaseName; }
    public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

    public String getPlantType() { return plantType; }
    public void setPlantType(String plantType) { this.plantType = plantType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getSymptoms() { return symptoms; }
    public void setSymptoms(List<String> symptoms) { this.symptoms = symptoms; }

    public List<String> getCauses() { return causes; }
    public void setCauses(List<String> causes) { this.causes = causes; }

    public TreatmentOptions getTreatments() { return treatments; }
    public void setTreatments(TreatmentOptions treatments) { this.treatments = treatments; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getTimeToTreat() { return timeToTreat; }
    public void setTimeToTreat(String timeToTreat) { this.timeToTreat = timeToTreat; }

    public String getRecoveryTime() { return recoveryTime; }
    public void setRecoveryTime(String recoveryTime) { this.recoveryTime = recoveryTime; }

    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}