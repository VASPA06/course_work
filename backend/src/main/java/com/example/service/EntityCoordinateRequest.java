package com.example.service;

public record EntityCoordinateRequest(
        Long id,
        Long genomeId,
        Integer x,
        Integer y,
        Long iterationId
) {

}
