package com.example.controller;

import com.example.entity.ExperimentEntity;
import com.example.service.ExperimentRequest;
import com.example.service.ModelManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/simulation")
@CrossOrigin(origins = "http://localhost:3000/", exposedHeaders = "Warning-Message") // Разрешаем фронтенду читать наш заголовок
public class SimulationController {

    private final ModelManager modelManager;

    public SimulationController(ModelManager modelManager) {
        this.modelManager = modelManager;
    }

    @PostMapping("/start")
    public ResponseEntity<SimulationStartResponse> startSimulation(
            @RequestBody ExperimentRequest request,
            @RequestParam(defaultValue = "10") Integer totalGenerations) {

        try {
            int maxIterations = request.maxIterations() != null ? request.maxIterations() : 54;

            // Запускаем симуляцию
            ExperimentEntity experiment = modelManager.startExperiment(request, maxIterations, totalGenerations);

            String warning = null;
            if (modelManager.isWasPreviousAborted()) {
                modelManager.setWasPreviousAborted(false);
                warning = "Предыдущий запущенный эксперимент был принудительно остановлен.";
            }
            return ResponseEntity.ok(new SimulationStartResponse(experiment, warning));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}

record SimulationStartResponse(
        ExperimentEntity experiment,
        String warningMessage
) {}