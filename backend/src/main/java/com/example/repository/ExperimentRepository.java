package com.example.repository;

import com.example.entity.ExperimentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExperimentRepository extends JpaRepository<ExperimentEntity,Long> {
}
