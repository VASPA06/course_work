package com.example.service;

public record ExperimentRequest(
        String name,
        Integer gridWidth,
        Integer gridHeight,
        Integer quantityPredators,
        Integer quantityPreys,
        Integer hunger,
        Integer speed,
        Integer lifeTime,
        Integer quantityFood,
        Integer radiusVision,
        Integer hungerAgents,
        Integer seed,
        Integer maxIterations
) {
}
