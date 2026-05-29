package com.example.service;

import com.example.entity.GenerationEntity;
import com.example.entity.IterationEntity;
import com.example.repository.IterationRepository;
import com.example.service.GenerationService;
import jakarta.transaction.Transactional;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

@Service
@Getter
@Setter
public class IterationService {
    private final IterationRepository repository;
    private final GenerationService generationService;
    private final EntityCoordinateService entityCoordinateService;

    public IterationService(IterationRepository repository, GenerationService generationService, EntityCoordinateService entityCoordinateService) {
        this.repository = repository;
        this.generationService = generationService;
        this.entityCoordinateService = entityCoordinateService;
    }

    @Transactional
    public IterationEntity createIteration(GenerationEntity generation, Integer stepNumber) {
        IterationEntity iteration = new IterationEntity();
        iteration.setGeneration(generation);
        iteration.setStepNumber(stepNumber);
        return repository.save(iteration);
    }

    public IterationEntity findById(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new RuntimeException("Could not find iteration by id: " + id));
    }
}
