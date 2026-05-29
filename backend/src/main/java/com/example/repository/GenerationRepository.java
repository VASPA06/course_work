package com.example.repository;

import com.example.entity.GenerationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GenerationRepository extends JpaRepository<GenerationEntity, Long> {
}
