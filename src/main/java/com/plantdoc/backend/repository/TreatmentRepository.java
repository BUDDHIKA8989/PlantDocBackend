package com.plantdoc.backend.repository;

import com.plantdoc.backend.model.Treatment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface TreatmentRepository extends MongoRepository<Treatment, String> {
    Optional<Treatment> findByDiseaseClass(String diseaseClass);
    List<Treatment> findByPlantType(String plantType);
    List<Treatment> findBySeverity(String severity);
    List<Treatment> findByPlantTypeAndSeverity(String plantType, String severity);
}