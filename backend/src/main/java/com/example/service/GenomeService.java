package com.example.service;

import com.example.entity.EntityTypeEntity;
import com.example.entity.GenerationEntity;
import com.example.entity.GenomeEntity;
import com.example.repository.GenomeRepository;
import jakarta.transaction.Transactional;
import lombok.Getter;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;

@Getter
@Service
public class GenomeService {

    private final GenomeRepository repository;
    private final EntityTypeService entityTypeService;
    private final EntityCoordinateService entityCoordinateService;

    public GenomeService(GenomeRepository repository, EntityTypeService entityTypeService, @Lazy EntityCoordinateService entityCoordinateService) {
        this.repository = repository;
        this.entityTypeService = entityTypeService;
        this.entityCoordinateService = entityCoordinateService;
    }

    public GenomeEntity findById(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new RuntimeException("Genome not find by id" + id));
    }
    public List<GenomeEntity> findGenomesByGenerationId(Long generationId) {
        return repository.findByGenerationId(generationId);
    }
    @Transactional
    public GenomeEntity createInitialGenome(EntityTypeEntity entityType, GenerationEntity generation, byte[] weights)
    {
        GenomeEntity genome = new GenomeEntity();
        genome.setGeneration(generation);
        genome.setEntityType(entityType);
        genome.setEntity1(null);
        genome.setEntity2(null);
        genome.setWeights(weights);

        return repository.save(genome);
    }
}
