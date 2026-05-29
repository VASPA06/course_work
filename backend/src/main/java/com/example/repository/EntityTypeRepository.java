package com.example.repository;

import com.example.entity.EntityTypeEntity;
import com.example.entity.ExperimentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Set;

public interface EntityTypeRepository extends JpaRepository<EntityTypeEntity, Long> {
    public Set<EntityTypeEntity> getEntityTypeByExperiment(ExperimentEntity experiment);
}
