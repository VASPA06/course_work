package com.example.dto;

public record EntityCoordinateDto(
        Integer x,
        Integer y,
        Integer entityCode,
        String entityTypeName
) {}