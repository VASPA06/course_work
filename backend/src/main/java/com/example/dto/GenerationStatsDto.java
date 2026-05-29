package com.example.dto;

public record GenerationStatsDto(
        Integer generationNumber,
        Double avgLifespanPrey,
        Double avgLifespanPredator,
        Integer preyEatenCount,
        Integer grassEatenCount,
        Integer diedOfOldAgeCount
) {}