package com.plantdoc.backend.service;

import com.plantdoc.backend.model.Treatment;
import com.plantdoc.backend.repository.TreatmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TreatmentService {

    @Autowired
    private TreatmentRepository treatmentRepository;

    public List<Treatment> getAllTreatments() {
        return treatmentRepository.findAll();
    }

    public Optional<Treatment> getTreatmentById(String id) {
        return treatmentRepository.findById(id);
    }

    public Optional<Treatment> getTreatmentByDiseaseClass(String diseaseClass) {
        return treatmentRepository.findByDiseaseClass(diseaseClass);
    }

    public List<Treatment> getTreatmentsByPlantType(String plantType) {
        return treatmentRepository.findByPlantType(plantType);
    }

    public List<Treatment> getTreatmentsBySeverity(String severity) {
        return treatmentRepository.findBySeverity(severity);
    }

    public Treatment saveTreatment(Treatment treatment) {
        return treatmentRepository.save(treatment);
    }

    public void deleteTreatment(String id) {
        treatmentRepository.deleteById(id);
    }
}