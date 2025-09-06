package com.plantdoc.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Test Controller to verify MongoDB connection and data
 */

@RestController
@RequestMapping("/api/test")
public class DevController {

    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * Test basic database connection
     */
    @GetMapping("/connection")
    public Map<String, Object> testConnection() {
        Map<String, Object> response = new HashMap<>();

        try {
            // Test database connection
            String dbName = mongoTemplate.getDb().getName();
            response.put("status", "success");
            response.put("message", "Successfully connected to MongoDB");
            response.put("database", dbName);
            response.put("timestamp", System.currentTimeMillis());

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to connect to MongoDB: " + e.getMessage());
            response.put("error", e.getClass().getSimpleName());
        }

        return response;
    }

    /**
     * Test collections and count documents
     */
    @GetMapping("/collections")
    public Map<String, Object> testCollections() {
        Map<String, Object> response = new HashMap<>();

        try {
            // Check each collection
            Map<String, Long> collectionCounts = new HashMap<>();

            // Count documents in each collection
            collectionCounts.put("users", mongoTemplate.count(new Query(), "users"));
            collectionCounts.put("treatments", mongoTemplate.count(new Query(), "treatments"));
            collectionCounts.put("diagnoses", mongoTemplate.count(new Query(), "diagnoses"));

            response.put("status", "success");
            response.put("collections", collectionCounts);
            response.put("totalDocuments", collectionCounts.values().stream().mapToLong(Long::longValue).sum());

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error accessing collections: " + e.getMessage());
        }

        return response;
    }

    /**
     * Test data retrieval - get sample users
     */
    @GetMapping("/users")
    public Map<String, Object> testUsers() {
        Map<String, Object> response = new HashMap<>();

        try {
            // Query to get all users (excluding passwords for security)
            Query query = new Query();
            query.fields().exclude("password");

            List<Map> users = mongoTemplate.find(query, Map.class, "users");

            response.put("status", "success");
            response.put("userCount", users.size());
            response.put("users", users);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error retrieving users: " + e.getMessage());
        }

        return response;
    }

    /**
     * Test data retrieval - get sample treatments
     */
    @GetMapping("/treatments")
    public Map<String, Object> testTreatments() {
        Map<String, Object> response = new HashMap<>();

        try {
            // Get all treatments
            List<Map> treatments = mongoTemplate.findAll(Map.class, "treatments");

            response.put("status", "success");
            response.put("treatmentCount", treatments.size());

            // Get just the disease classes and names for summary
            List<Map<String, String>> treatmentSummary = treatments.stream()
                    .map(treatment -> {
                        Map<String, String> summary = new HashMap<>();
                        summary.put("diseaseClass", (String) treatment.get("diseaseClass"));
                        summary.put("diseaseName", (String) treatment.get("diseaseName"));
                        summary.put("plantType", (String) treatment.get("plantType"));
                        summary.put("severity", (String) treatment.get("severity"));
                        return summary;
                    })
                    .toList();

            response.put("treatments", treatmentSummary);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error retrieving treatments: " + e.getMessage());
        }

        return response;
    }

    /**
     * Test specific query - find tomato treatments
     */
    @GetMapping("/tomato-treatments")
    public Map<String, Object> testTomatoTreatments() {
        Map<String, Object> response = new HashMap<>();

        try {
            // Query for tomato-specific treatments
            Query query = new Query(Criteria.where("plantType").is("TOMATO"));
            List<Map> tomatoTreatments = mongoTemplate.find(query, Map.class, "treatments");

            response.put("status", "success");
            response.put("tomatoTreatmentCount", tomatoTreatments.size());
            response.put("treatments", tomatoTreatments.stream()
                    .map(treatment -> Map.of(
                            "diseaseClass", treatment.get("diseaseClass"),
                            "diseaseName", treatment.get("diseaseName"),
                            "severity", treatment.get("severity")
                    ))
                    .toList());

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error querying tomato treatments: " + e.getMessage());
        }

        return response;
    }

    /**
     * Comprehensive health check
     */
    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        Map<String, Object> response = new HashMap<>();

        try {
            // Database connection
            String dbName = mongoTemplate.getDb().getName();

            // Collection counts
            long userCount = mongoTemplate.count(new Query(), "users");
            long treatmentCount = mongoTemplate.count(new Query(), "treatments");
            long diagnosisCount = mongoTemplate.count(new Query(), "diagnoses");

            // Sample data verification
            boolean hasUsers = userCount > 0;
            boolean hasTreatments = treatmentCount > 0;
            boolean hasDiagnoses = diagnosisCount >= 0; // Diagnoses can be 0 initially

            response.put("status", "healthy");
            response.put("database", dbName);
            response.put("collections", Map.of(
                    "users", userCount,
                    "treatments", treatmentCount,
                    "diagnoses", diagnosisCount
            ));
            response.put("dataIntegrity", Map.of(
                    "hasUsers", hasUsers,
                    "hasTreatments", hasTreatments,
                    "hasDiagnoses", hasDiagnoses,
                    "overallHealth", hasUsers && hasTreatments ? "GOOD" : "NEEDS_ATTENTION"
            ));
            response.put("timestamp", System.currentTimeMillis());

        } catch (Exception e) {
            response.put("status", "unhealthy");
            response.put("error", e.getMessage());
        }

        return response;
    }
}