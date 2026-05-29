package com.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.HashSet;
import java.util.Set;
@Slf4j
@Getter
@Setter
@Entity
@Table(name = "experiments")
public class ExperimentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private Integer gridWidth;
    private Integer gridHeight;
    private Integer quantityPredators;
    private Integer quantityPreys;
    private Integer speedAgents;
    private Integer lifetimeAgents;
    private Integer quantityFood;
    private Integer radiusVisionAgents;
    private Integer hungerAgents;
    private Integer seed;
    @JsonIgnore
    @OneToMany(mappedBy = "experiment", cascade = CascadeType.ALL)
    private Set<GenerationEntity> generations;
    @JsonIgnore
    @OneToMany(mappedBy = "experiment", cascade = CascadeType.ALL)
    private Set<EntityTypeEntity> entityTypes = new HashSet<EntityTypeEntity>();
    @JsonIgnore
    @OneToMany(mappedBy = "experiment", cascade = CascadeType.ALL)
    private Set<GenomeEntity> genomes = new HashSet<>();
}
