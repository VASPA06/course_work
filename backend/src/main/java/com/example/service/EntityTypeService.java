package com.example.service;

import com.example.entity.EntityTypeEntity;
import com.example.entity.ExperimentEntity;
import com.example.repository.EntityTypeRepository;
import com.example.repository.ExperimentRepository;
import jakarta.transaction.Transactional;
import lombok.Getter;
import org.springframework.stereotype.Service;

@Getter
@Service
public class EntityTypeService {
    private final EntityTypeRepository repository;
    private final ExperimentRepository experimentRepository;

    public EntityTypeService(EntityTypeRepository repository, ExperimentRepository experimentRepository) {
        this.repository = repository;
        this.experimentRepository = experimentRepository;
    }
    @Transactional
    public EntityTypeEntity createEntityType(String entityName, Integer entityCode, Long experimentId) {
        ExperimentEntity experiment = experimentRepository.getReferenceById(experimentId);
        EntityTypeEntity entity = new EntityTypeEntity(entityCode, entityName, experiment);
        return repository.save(entity);
    }
    public EntityTypeEntity findById(Long id) {
        return  repository.findById(id).orElseThrow(
                () -> new RuntimeException("Could not entity type by id:" + id));
    }
}
