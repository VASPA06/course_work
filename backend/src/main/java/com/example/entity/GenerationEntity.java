package com.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Getter
@Setter
@Entity

@Table(name = "generations")
public class GenerationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "experiment_id")
    private ExperimentEntity experiment;
    @OneToMany(mappedBy = "generation", cascade = CascadeType.ALL)
    private Set<GenomeEntity> genomes;
    @OneToMany(mappedBy = "generation", cascade = CascadeType.ALL)
    private Set<IterationEntity> iterations;

    private Integer maxQuantityIterations;
    @Column(name = "avg_lifespan_prey")
    private Double avgLifespanPrey;

    @Column(name = "avg_lifespan_predator")
    private Double avgLifespanPredator;

    @Column(name = "prey_eaten_count")
    private Integer preyEatenCount;

    @Column(name = "grass_eaten_count")
    private Integer grassEatenCount;

    @Column(name = "died_of_old_age_count")
    private Integer diedOfOldAgeCount;
}
