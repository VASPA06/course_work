package com.example.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Entity
@Slf4j
@Getter
@Setter
@Table(name = "genomes")
public class GenomeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne()
    @JoinColumn(name = "entity_type_id")
    private EntityTypeEntity entityType;
    @ManyToOne
    @JoinColumn(name = "generation_id")
    private GenerationEntity generation;
    @ManyToOne()
    @JoinColumn(name = "parent1_id")
    private EntityCoordinateEntity entity1;
    @ManyToOne()
    @JoinColumn(name = "parent2_id")
    private EntityCoordinateEntity entity2;
    private byte[] weights;
    @OneToMany(mappedBy = "genome", cascade = CascadeType.ALL)
    private Set<EntityCoordinateEntity> coordinates;
    @ManyToOne
    @JoinColumn(name = "experiment_id")
    private ExperimentEntity experiment;
}
