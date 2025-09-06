package com.plantdoc.backend.service;

import com.plantdoc.backend.model.Diagnosis;
import com.plantdoc.backend.model.Treatment;
import com.plantdoc.backend.model.PredictionResponse;
import com.plantdoc.backend.repository.DiagnosisRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PredictionService {

    @Autowired
    private MLModelService mlModelService;

    @Autowired
    private TreatmentService treatmentService;

    @Autowired
    private DiagnosisRepository diagnosisRepository;

    public PredictionResponse predictAndSave(String userId, MultipartFile imageFile, String imageUrl) throws Exception {
        // Make prediction using ML model
        MLModelService.PredictionResult mlResult = mlModelService.predict(imageFile);

        // Get treatment information
        Optional<Treatment> treatmentOpt = treatmentService.getTreatmentByDiseaseClass(mlResult.getPredictedClass());

        // Create diagnosis record
        Diagnosis diagnosis = new Diagnosis();
        diagnosis.setUserId(userId);
        diagnosis.setImageUrl(imageUrl);
        diagnosis.setOriginalFileName(imageFile.getOriginalFilename());
        diagnosis.setPlantType(mlResult.getPlantType());
        diagnosis.setStatus("COMPLETED");

        // Set prediction details
        Diagnosis.Prediction prediction = new Diagnosis.Prediction();
        prediction.setDiseaseClass(mlResult.getPredictedClass());
        prediction.setDiseaseName(mlResult.getDiseaseName());
        prediction.setConfidence(mlResult.getConfidence());
        prediction.setConfidenceLevel(mlResult.getConfidenceLevel());
        diagnosis.setPrediction(prediction);

        // Save diagnosis
        diagnosis = diagnosisRepository.save(diagnosis);

        // Create response
        PredictionResponse response = new PredictionResponse();
        response.setDiagnosisId(diagnosis.getId());
        response.setDiseaseClass(mlResult.getPredictedClass());
        response.setDiseaseName(mlResult.getDiseaseName());
        response.setConfidence(mlResult.getConfidence());
        response.setConfidenceLevel(mlResult.getConfidenceLevel());
        response.setPlantType(mlResult.getPlantType());

        // Add treatment if available
        if (treatmentOpt.isPresent()) {
            response.setTreatment(treatmentOpt.get());
        }

        return response;
    }
}