package com.example.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Entity
@Slf4j
@Getter
@Setter
@Table(name = "entity_coordinates")
public class EntityCoordinateEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "iteration_id")
    private IterationEntity iteration;

    @ManyToOne
    @JoinColumn(name = "genome_id")
    private GenomeEntity genome;

    private Integer x;
    private Integer y;

}
