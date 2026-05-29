package com.model.grid;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class Cell {
    private final int x;
    private final int y;
    private final List<Entity> entitiesInCell = new ArrayList<>();

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void addEntity(Entity entity) {
        entitiesInCell.add(entity);
    }

    public void removeEntity(Entity entity) {
        entitiesInCell.remove(entity);
    }
}
