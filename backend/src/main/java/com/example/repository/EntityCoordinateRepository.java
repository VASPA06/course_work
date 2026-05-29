package com.example.repository;

import com.example.entity.EntityCoordinateEntity;
import com.example.entity.GenomeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EntityCoordinateRepository extends JpaRepository<EntityCoordinateEntity, Long> {


    EntityCoordinateEntity findByGenome(GenomeEntity genome);

    @Query("SELECT ec FROM EntityCoordinateEntity ec " +
            "WHERE ec.iteration.generation.experiment.id = :experimentId " +
            "AND ec.iteration.stepNumber = :stepNumber")
    List<EntityCoordinateEntity> findCoordinatesByExperimentAndStep(
            @Param("experimentId") Long experimentId,
            @Param("stepNumber") Integer stepNumber);
    @Query("SELECT COALESCE(MAX(it.stepNumber), 1) " +
            "FROM IterationEntity it " +
            "WHERE it.generation.experiment.id = :experimentId")
    Integer findMaxStepNumberByExperimentId(@Param("experimentId") Long experimentId);
    @Query("SELECT ec FROM EntityCoordinateEntity ec " +
            "WHERE ec.iteration.generation.id = :generationId " +
            "AND ec.iteration.stepNumber = :stepNumber")
    List<EntityCoordinateEntity> findCoordinatesByGenerationAndStep(
            @Param("generationId") Long generationId,
            @Param("stepNumber") Integer stepNumber);
}