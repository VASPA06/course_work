package com.example.dto;

public record ExperimentMetadataDto(
        Long id,
        String name,
        Integer gridWidth,
        Integer gridHeight,
        Integer totalSteps,
        Integer totalGenerations
) {}