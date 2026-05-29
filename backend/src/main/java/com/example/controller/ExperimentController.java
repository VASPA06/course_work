package com.example.controller;

import com.example.dto.EntityCoordinateDto;
import com.example.dto.ExperimentMetadataDto;
import com.example.entity.ExperimentEntity;
import com.example.service.ExperimentRequest;
import com.example.service.ExperimentService;
import com.example.service.ModelManager;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/experiments")
@CrossOrigin(origins = "http://localhost:3000/")
public class ExperimentController {
    private final ExperimentService experimentService;
    private final ModelManager modelManager; // Внедряем ModelManager
    public ExperimentController(ExperimentService experimentService, ModelManager modelManager) {
        this.experimentService = experimentService;
        this.modelManager = modelManager;
    }


    @GetMapping
    public List<ExperimentEntity> findAllExperiment() {
        return experimentService.findAllExperiment();
    }

    @GetMapping("/{id}")
    public ExperimentEntity findExperimentById(@PathVariable Long id) {
        return experimentService.findById(id);
    }

    @GetMapping("/{id}/metadata")
    public ExperimentMetadataDto getExperimentMetadata(@PathVariable Long id) {
        return experimentService.getExperimentMetadata(id);
    }

    @PostMapping("/start")
    public ExperimentEntity startSimulation(@RequestBody ExperimentRequest request,
                                            @RequestParam(defaultValue = "50") Integer maxIterations,
                                            @RequestParam(defaultValue = "10") Integer totalGenerations) { // <--- Принимаем число поколений
        return modelManager.startExperiment(request, maxIterations, totalGenerations);
    }

    @GetMapping("/{id}/steps/{stepNumber}/coordinates")
    public List<EntityCoordinateDto> getCoordinatesForStep(
            @PathVariable Long id,
            @PathVariable Integer stepNumber,
            @RequestParam(defaultValue = "1") Integer generationNumber) { // <--- Принимаем номер поколения (default = 1)
        return experimentService.getCoordinatesForStep(id, stepNumber, generationNumber);
    }

    @GetMapping("/{id}/stats")
    public List<com.example.dto.GenerationStatsDto> getExperimentStats(@PathVariable Long id) {
        return experimentService.getExperimentEvolutionStats(id);
    }
}