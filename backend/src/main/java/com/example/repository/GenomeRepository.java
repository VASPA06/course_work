package com.example.repository;

import com.example.entity.GenomeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GenomeRepository extends JpaRepository<GenomeEntity, Long> {

    List<GenomeEntity> findByGenerationId(Long generationId);
}