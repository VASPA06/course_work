package com.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;

import java.util.Set;
@Entity
@Table(name = "entity_types")
@Getter
@Setter
@Lazy
public class EntityTypeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @OneToMany(mappedBy = "entityType")
    private Set<GenomeEntity> genome;
    public EntityTypeEntity(Integer entityCode, String entityName, ExperimentEntity experiment) {
        this.entityCode = entityCode;
        this.name = entityName;
        this.experiment = experiment;
    }
    public EntityTypeEntity() {
    }

    @JsonIgnore
    @ManyToOne()
    @JoinColumn(name = "experiment_id")
    private ExperimentEntity experiment;
    private Integer entityCode;

}
