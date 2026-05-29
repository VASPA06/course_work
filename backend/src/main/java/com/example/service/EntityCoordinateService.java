package com.example.service;

import com.example.entity.EntityCoordinateEntity;
import com.example.entity.GenomeEntity;
import com.example.repository.EntityCoordinateRepository;
import jakarta.transaction.Transactional;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Getter
@Slf4j
@Service
public class EntityCoordinateService {
    private final EntityCoordinateRepository repository;
    private final GenomeService genomeService;
    private final IterationService iterationService;
    public EntityCoordinateService(EntityCoordinateRepository repository, GenomeService genomeService, @Lazy IterationService iterationService) {
        this.repository = repository;
        this.genomeService = genomeService;
        this.iterationService = iterationService;
    }
    public EntityCoordinateEntity findById(Long id) {
        return  repository.findById(id).orElseThrow(
                () -> new RuntimeException("Could not find entity coordinate by id:" + id));
    }
    @Transactional
    public EntityCoordinateEntity updateEntityCoordinate(EntityCoordinateRequest request) {
        EntityCoordinateEntity entity = null;
        if (request.genomeId() != null) {
            GenomeEntity genome = genomeService.findById(request.genomeId());
            entity = new EntityCoordinateEntity();
            entity.setGenome(genome);
        }
        else if (request.id() != null) {
            entity = findById(request.id());
        }
        else {
            log.info("Creating new food");
            entity = new EntityCoordinateEntity();
            entity.setGenome(null);
        }
        entity.setX(request.x());
        entity.setY(request.y());
        entity.setIteration(iterationService.findById(request.iterationId()));
        return repository.save(entity);
    }

}

