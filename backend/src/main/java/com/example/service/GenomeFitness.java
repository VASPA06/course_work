package com.example.service;

import com.example.entity.GenomeEntity;
import lombok.Getter;

@Getter
public class GenomeFitness {
    private final GenomeEntity genome;
    private final int fitness;

    public GenomeFitness(GenomeEntity genome, int fitness) {
        this.genome = genome;
        this.fitness = fitness;
    }
}