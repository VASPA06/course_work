package com.model.grid;

import lombok.Getter;

import java.util.List;
import java.util.Random;
@Getter
public class Entity {
    protected int x;
    protected int y;
    protected int entityCode;
    public Entity(int entityCode) {
        this.entityCode = entityCode;
    }
    public Entity setCoordinates(int x, int y) {
        this.x = x;
        this.y = y;
        return this;
    }

}
