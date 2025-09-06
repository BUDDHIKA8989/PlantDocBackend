package com.plantdoc.backend.controller;

import com.plantdoc.backend.model.Diagnosis;
import com.plantdoc.backend.repository.DiagnosisRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/diagnoses")
@CrossOrigin(origins = "*")
public class DiagnosisController {

    @Autowired
    private DiagnosisRepository diagnosisRepository;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Diagnosis>> getDiagnosesByUser(@PathVariable String userId) {
        List<Diagnosis> diagnoses = diagnosisRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return ResponseEntity.ok(diagnoses);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Diagnosis>> getDiagnosesByStatus(@PathVariable String status) {
        List<Diagnosis> diagnoses = diagnosisRepository.findByStatus(status);
        return ResponseEntity.ok(diagnoses);
    }

    @GetMapping("/expert-review-requested")
    public ResponseEntity<List<Diagnosis>> getDiagnosesNeedingExpertReview() {
        List<Diagnosis> diagnoses = diagnosisRepository.findByExpertReviewRequested(true);
        return ResponseEntity.ok(diagnoses);
    }

    @GetMapping
    public ResponseEntity<List<Diagnosis>> getAllDiagnoses() {
        return ResponseEntity.ok(diagnosisRepository.findAll());
    }
}