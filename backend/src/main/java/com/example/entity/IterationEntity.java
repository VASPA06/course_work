package com.example.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;
@Getter
@Setter
@Entity
@Table(name = "iterations")
public class IterationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToMany(mappedBy = "iteration")
    private Set<EntityCoordinateEntity> entityCoordinate;
    @ManyToOne
    @JoinColumn(name = "generation_id")
    private GenerationEntity generation;
    private Integer stepNumber;

}
