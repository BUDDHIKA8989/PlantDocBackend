package com.plantdoc.backend.controller;

import com.plantdoc.backend.service.PredictionService;
import com.plantdoc.backend.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/predict")
@CrossOrigin(origins = "*")
public class PredictionController {

    @Autowired
    private PredictionService predictionService;

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> predictDisease(
            @RequestParam("image") MultipartFile file,
            @RequestParam(value = "userId", required = false, defaultValue = "anonymous") String userId) {

        Map<String, Object> response = new HashMap<>();

        try {
            // Validate file
            if (file.isEmpty()) {
                response.put("status", "error");
                response.put("message", "Please upload an image file");
                return ResponseEntity.badRequest().body(response);
            }

            // Store file and get the path
            String imageUrl = fileStorageService.storeFile(file);

            // Make prediction and save to database
            var result = predictionService.predictAndSave(userId, file, imageUrl);

            response.put("status", "success");
            response.put("data", result);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Prediction failed: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}