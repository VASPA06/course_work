package com.example.service;

import com.example.entity.ExperimentEntity;
import com.example.entity.GenerationEntity;
import com.example.repository.GenerationRepository;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;
@Getter
@Setter
@Service
public class GenerationService {
    private final GenerationRepository repository;
    private final ExperimentService experimentService;
    public GenerationService(GenerationRepository repository,
                             ExperimentService experimentService) {
        this.repository = repository;
        this.experimentService = experimentService;
    }
    public GenerationEntity createGeneration(Long idExperiment, Integer maxCountIterations) {
        ExperimentEntity experiment = getExperimentService().findById(idExperiment);
        GenerationEntity generation = new GenerationEntity();
        generation.setExperiment(experiment);
        generation.setMaxQuantityIterations(maxCountIterations);
        return repository.save(generation);
    }
    public GenerationEntity save(GenerationEntity generation) {
        return repository.save(generation);
    }
}
