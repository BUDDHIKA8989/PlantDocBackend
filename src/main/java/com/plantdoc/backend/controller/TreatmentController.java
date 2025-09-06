package com.plantdoc.backend.controller;

import com.plantdoc.backend.model.Treatment;
import com.plantdoc.backend.service.TreatmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/treatments")
@CrossOrigin(origins = "*")

public class TreatmentController {

    @Autowired
    private TreatmentService treatmentService;

    @GetMapping
    public ResponseEntity<List<Treatment>> getAllTreatments() {
        return ResponseEntity.ok(treatmentService.getAllTreatments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getTreatmentById(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();

        Optional<Treatment> treatmentOpt = treatmentService.getTreatmentById(id);
        if (treatmentOpt.isPresent()) {
            response.put("status", "success");
            response.put("treatment", treatmentOpt.get());
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            response.put("message", "Treatment not found");
            return ResponseEntity.notFound().build();
        }
    }
    @PostMapping
    public ResponseEntity<Map<String, Object>> createTreatment(@RequestBody Treatment treatment) {
        Map<String, Object> response = new HashMap<>();

        try {
            Treatment savedTreatment = treatmentService.saveTreatment(treatment);
            response.put("status", "success");
            response.put("treatment", savedTreatment);
            response.put("message", "Treatment created successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to create treatment: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateTreatment(@PathVariable String id, @RequestBody Treatment treatment) {
        Map<String, Object> response = new HashMap<>();

        try {
            treatment.setId(id);
            treatment.setUpdatedAt(LocalDateTime.now());
            Treatment updatedTreatment = treatmentService.saveTreatment(treatment);
            response.put("status", "success");
            response.put("treatment", updatedTreatment);
            response.put("message", "Treatment updated successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to update treatment: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteTreatment(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();

        try {
            treatmentService.deleteTreatment(id);
            response.put("status", "success");
            response.put("message", "Treatment deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to delete treatment");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/disease/{diseaseClass}")
    public ResponseEntity<Map<String, Object>> getTreatmentByDiseaseClass(@PathVariable String diseaseClass) {
        Map<String, Object> response = new HashMap<>();

        Optional<Treatment> treatmentOpt = treatmentService.getTreatmentByDiseaseClass(diseaseClass);
        if (treatmentOpt.isPresent()) {
            response.put("status", "success");
            response.put("treatment", treatmentOpt.get());
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            response.put("message", "Treatment not found for disease: " + diseaseClass);
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/plant/{plantType}")
    public ResponseEntity<List<Treatment>> getTreatmentsByPlantType(@PathVariable String plantType) {
        return ResponseEntity.ok(treatmentService.getTreatmentsByPlantType(plantType));
    }

    @GetMapping("/severity/{severity}")
    public ResponseEntity<List<Treatment>> getTreatmentsBySeverity(@PathVariable String severity) {
        return ResponseEntity.ok(treatmentService.getTreatmentsBySeverity(severity));
    }
}