package com.example.controller;

import com.example.entity.EntityTypeEntity;
import com.example.service.EntityTypeService;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/entityTypes")
@RestController
@CrossOrigin(origins = "http://localhost:3000/")
public class EntityTypeController {
    private final EntityTypeService entityTypeService;

    public EntityTypeController(EntityTypeService entityTypeService) {
        this.entityTypeService = entityTypeService;
    }

    @PostMapping
    public EntityTypeEntity createEntityType(@RequestBody EntityTypeEntity entity) {
        return entityTypeService.createEntityType(entity.getName(), entity.getEntityCode(), entity.getExperiment().getId());
    }


}
