package com.plantdoc.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MLModelService {

    @Value("${ml.api.url:http://localhost:5000}")
    private String mlApiUrl;

    private final RestTemplate restTemplate;

    public MLModelService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Make prediction using the ML model API
     */
    public PredictionResult predict(MultipartFile imageFile) throws IOException {
        try {
            // Convert image to base64
            byte[] imageBytes = imageFile.getBytes();
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);

            // Prepare request
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("image", base64Image);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);

            // Make API call
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    mlApiUrl + "/predict",
                    request,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = response.getBody();
                return parseResponse(responseBody);
            } else {
                throw new RuntimeException("ML API returned error: " + response.getStatusCode());
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to get prediction from ML model: " + e.getMessage(), e);
        }
    }

    /**
     * Check if ML model API is healthy
     */
    public boolean isModelHealthy() {
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(
                    mlApiUrl + "/health",
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> body = response.getBody();
                return "healthy".equals(body.get("status"));
            }
            return false;

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Parse the ML API response into our PredictionResult object
     */
    private PredictionResult parseResponse(Map<String, Object> responseBody) {
        String status = (String) responseBody.get("status");

        if (!"success".equals(status)) {
            throw new RuntimeException("ML model prediction failed: " + responseBody.get("message"));
        }

        String predictedClass = (String) responseBody.get("predicted_class");
        Double confidence = ((Number) responseBody.get("confidence")).doubleValue();
        List<Map<String, Object>> allPredictions = (List<Map<String, Object>>) responseBody.get("all_predictions");

        PredictionResult result = new PredictionResult();
        result.setPredictedClass(predictedClass);
        result.setConfidence(confidence);
        result.setDiseaseName(extractDiseaseName(predictedClass));
        result.setPlantType(extractPlantType(predictedClass));
        result.setConfidenceLevel(determineConfidenceLevel(confidence));

        // Convert all predictions
        if (allPredictions != null) {
            result.setAllPredictions(allPredictions);
        }

        return result;
    }

    /**
     * Extract human-readable disease name from class name
     */
    private String extractDiseaseName(String className) {
        if (className == null) return "Unknown";

        // Convert class names to readable names
        Map<String, String> diseaseNames = new HashMap<>();
        diseaseNames.put("Tomato_Early_blight", "Early Blight");
        diseaseNames.put("Tomato_Late_blight", "Late Blight");
        diseaseNames.put("Tomato_healthy", "Healthy Plant");
        diseaseNames.put("Tomato_Bacterial_spot", "Bacterial Spot");
        diseaseNames.put("Tomato_Leaf_Mold", "Leaf Mold");
        diseaseNames.put("Tomato_Septoria_leaf_spot", "Septoria Leaf Spot");
        diseaseNames.put("Tomato_Spider_mites_Two_spotted_spider_mite", "Spider Mites");
        diseaseNames.put("Tomato__Target_Spot", "Target Spot");
        diseaseNames.put("Tomato__Tomato_mosaic_virus", "Mosaic Virus");
        diseaseNames.put("Tomato__Tomato_YellowLeaf__Curl_Virus", "Yellow Leaf Curl Virus");
        diseaseNames.put("Potato___Early_blight", "Early Blight");
        diseaseNames.put("Potato___Late_blight", "Late Blight");
        diseaseNames.put("Potato___healthy", "Healthy Plant");
        diseaseNames.put("Pepper__bell___Bacterial_spot", "Bacterial Spot");
        diseaseNames.put("Pepper__bell___healthy", "Healthy Plant");

        return diseaseNames.getOrDefault(className, className.replace("_", " "));
    }

    /**
     * Extract plant type from class name
     */
    private String extractPlantType(String className) {
        if (className == null) return "UNKNOWN";

        if (className.startsWith("Tomato")) return "TOMATO";
        if (className.startsWith("Potato")) return "POTATO";
        if (className.startsWith("Pepper")) return "PEPPER";

        return "UNKNOWN";
    }

    /**
     * Determine confidence level based on confidence score
     */
    private String determineConfidenceLevel(Double confidence) {
        if (confidence >= 0.8) return "HIGH";
        if (confidence >= 0.6) return "MEDIUM";
        return "LOW";
    }

    /**
     * Inner class to represent prediction results
     */
    public static class PredictionResult {
        private String predictedClass;
        private String diseaseName;
        private String plantType;
        private Double confidence;
        private String confidenceLevel;
        private List<Map<String, Object>> allPredictions;

        // Getters and Setters
        public String getPredictedClass() { return predictedClass; }
        public void setPredictedClass(String predictedClass) { this.predictedClass = predictedClass; }

        public String getDiseaseName() { return diseaseName; }
        public void setDiseaseName(String diseaseName) { this.diseaseName = diseaseName; }

        public String getPlantType() { return plantType; }
        public void setPlantType(String plantType) { this.plantType = plantType; }

        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }

        public String getConfidenceLevel() { return confidenceLevel; }
        public void setConfidenceLevel(String confidenceLevel) { this.confidenceLevel = confidenceLevel; }

        public List<Map<String, Object>> getAllPredictions() { return allPredictions; }
        public void setAllPredictions(List<Map<String, Object>> allPredictions) { this.allPredictions = allPredictions; }
    }
}