package com.model.grid;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Grid {
    @Getter
    private Cell[][] grid;
    @Getter
    private final int width;
    @Getter
    private final int height;
    public Grid(int sizeGridX, int sizeGridY) {
        this.width= sizeGridX;
        this.height = sizeGridY;
        this.grid = new Cell[sizeGridX][sizeGridY];
        for (int i = 0; i < sizeGridX; i++) {
            for (int j = 0; j < sizeGridY; j++) {
                grid[i][j] = new Cell(i, j);
            }
        }
    }

    public void fillGridEntities(int entityCode, int countEntities, int seed) {
        Random random = new Random(seed);
        for(int counter = 0; counter < countEntities; counter++) {
            int x = random.nextInt(this.getWidth());
            int y = random.nextInt(this.getHeight());
            Entity entity = new Entity(entityCode).setCoordinates(x, y);
            addEntity(entity);
        }
    }

    public void addEntity(Entity entity) {
        int x = entity.getX();
        int y = entity.getY();
        x = Math.max(0, Math.min(x, width - 1));
        y = Math.max(0, Math.min(y, height - 1));
        grid[x][y].addEntity(entity);
    }

    public List<Entity> getEntitiesAt(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return new ArrayList<>();
        return grid[x][y].getEntitiesInCell();
    }

    public void removeEntity(Entity entity) {
        int x = entity.getX();
        int y = entity.getY();
        if (x >= 0 && x < width && y >= 0 && y < height) {
            grid[x][y].getEntitiesInCell().remove(entity);
        }
    }
    public List<Entity> getEntitiesInGrid() {
        List<Entity> entities = new ArrayList<Entity>();
        for (int i = 0; i < getWidth(); i++) {
            for (int j = 0; j < getHeight(); j++) {
                entities.addAll(grid[i][j].getEntitiesInCell());
            }
        }
        return entities;
    }
}
