package com.example.service;

import com.example.dto.EntityCoordinateDto;
import com.example.dto.ExperimentMetadataDto;
import com.example.dto.GenerationStatsDto;
import com.example.entity.*;
import com.example.repository.EntityCoordinateRepository;
import com.example.repository.ExperimentRepository;
import com.example.service.ExperimentRequest;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ExperimentService {
    private final EntityCoordinateRepository entityCoordinateRepository;
    private final ExperimentRepository repository;
    private final EntityTypeService entityTypeService;

    public ExperimentService(EntityCoordinateRepository entityCoordinateRepository,
                             ExperimentRepository repository,
                             EntityTypeService entityTypeService) {
        this.entityCoordinateRepository = entityCoordinateRepository;
        this.repository = repository;
        this.entityTypeService = entityTypeService;
    }

    @Transactional
    public ExperimentEntity createExperiment(ExperimentRequest request) {
        ExperimentEntity entity = new ExperimentEntity();
        entity.setName(request.name());
        entity.setGridHeight(request.gridHeight());
        entity.setGridWidth(request.gridWidth());
        entity.setQuantityFood(request.quantityFood());
        entity.setQuantityPredators(request.quantityPredators());
        entity.setQuantityPreys(request.quantityPreys());
        entity.setSpeedAgents(request.speed());
        entity.setHungerAgents(request.hungerAgents());
        entity.setLifetimeAgents(request.lifeTime());
        entity.setRadiusVisionAgents(request.radiusVision());
        entity.setSeed(request.seed());
        return repository.save(entity);
    }

    @Transactional
    public ExperimentEntity setupFullExperiment(ExperimentRequest request) {
        ExperimentEntity experiment = createExperiment(request);
        EntityTypeEntity predator = entityTypeService.createEntityType("Хищник", 1, experiment.getId());
        EntityTypeEntity prey = entityTypeService.createEntityType("Жертва", 2, experiment.getId());
        EntityTypeEntity food = entityTypeService.createEntityType("Еда", 3, experiment.getId());
        experiment.getEntityTypes().add(predator);
        experiment.getEntityTypes().add(prey);
        experiment.getEntityTypes().add(food);

        return experiment;
    }

    public List<ExperimentEntity> findAllExperiment() {
        return repository.findAll();
    }

    public ExperimentEntity findById(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new RuntimeException("Could not find experiment by ID:" + id));
    }
    @Transactional()
    public ExperimentMetadataDto getExperimentMetadata(Long id) {
        ExperimentEntity experiment = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Эксперимент не найден"));

        int totalSteps = experiment.getGenerations().stream()
                .mapToInt(GenerationEntity::getMaxQuantityIterations)
                .findFirst()
                .orElse(50);

        int totalGenerations = experiment.getGenerations().size();

        return new ExperimentMetadataDto(
                experiment.getId(),
                experiment.getName(),
                experiment.getGridWidth(),
                experiment.getGridHeight(),
                totalSteps,
                totalGenerations
        );
    }

    @Transactional()
    public List<EntityCoordinateDto> getCoordinatesForStep(Long experimentId, Integer stepNumber, Integer generationNumber) {
        ExperimentEntity experiment = repository.findById(experimentId)
                .orElseThrow(() -> new RuntimeException("Эксперимент не найден"));

        List<GenerationEntity> gens = new ArrayList<>(experiment.getGenerations());
        gens.sort(Comparator.comparing(GenerationEntity::getId));

        int genIndex = generationNumber - 1;
        if (genIndex < 0 || genIndex >= gens.size()) {
            return Collections.emptyList();
        }

        GenerationEntity targetGen = gens.get(genIndex);

        List<EntityCoordinateEntity> coords = entityCoordinateRepository
                .findCoordinatesByGenerationAndStep(targetGen.getId(), stepNumber);

        return coords.stream().map(c -> {
            Integer entityCode = 3;
            String typeName = "Еда";

            if (c.getGenome() != null && c.getGenome().getEntityType() != null) {
                entityCode = c.getGenome().getEntityType().getEntityCode();
                typeName = c.getGenome().getEntityType().getName();
            }

            return new EntityCoordinateDto(
                    c.getX(),
                    c.getY(),
                    entityCode,
                    typeName
            );
        }).toList();
    }

    @Transactional
    public Set<EntityTypeEntity> getEntityTypes(Long experimentId) {
        ExperimentEntity experiment = repository.findById(experimentId)
                .orElseThrow(() -> new RuntimeException("Эксперимент не найден"));

        return new HashSet<>(experiment.getEntityTypes());
    }
    @Transactional()
    public List<GenerationStatsDto> getExperimentEvolutionStats(Long id) {
        ExperimentEntity experiment = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Эксперимент не найден"));

        List<GenerationEntity> gens = new ArrayList<>(experiment.getGenerations());
        gens.sort(Comparator.comparing(GenerationEntity::getId));

        int index = 1;
        List<GenerationStatsDto> stats = new ArrayList<>();
        for (GenerationEntity g : gens) {
            stats.add(new GenerationStatsDto(
                    index++,
                    g.getAvgLifespanPrey() != null ? g.getAvgLifespanPrey() : 0.0,
                    g.getAvgLifespanPredator() != null ? g.getAvgLifespanPredator() : 0.0,
                    g.getPreyEatenCount() != null ? g.getPreyEatenCount() : 0,
                    g.getGrassEatenCount() != null ? g.getGrassEatenCount() : 0,
                    g.getDiedOfOldAgeCount() != null ? g.getDiedOfOldAgeCount() : 0
            ));
        }
        return stats;
    }
}