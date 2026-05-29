package com.model.agents;

import com.model.grid.Entity;
import com.model.grid.Grid;
import com.model.ml.neuron_network.NeuronNetwork;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Getter
@Setter
public abstract class Agent extends Entity {
    protected NeuronNetwork brain;
    protected Long genomeId;
    protected Map<String, Double> paramsAgent = new LinkedHashMap<>();
    private final Random random;
    private final Map<String, Double> configParamAgent;
    protected Agent(int entityCode, NeuronNetwork brain, int seed, Map<String, Double> config) {
        super(entityCode);
        this.brain = brain;
        this.random = new Random(seed + entityCode);
        this.configParamAgent = config;
        this.setRules(this.paramsAgent);
    }
    public abstract void setRules(Map<String, Double> params);
    public Double[] getParams() {
        return paramsAgent.values().toArray(new Double[0]);
    }
    public void updateParam(String name, Double delta) {
        paramsAgent.put(name, paramsAgent.getOrDefault(name, 0.0) + delta);
    }
    public Double getParam(String param) {
        return paramsAgent.getOrDefault(param, 0.0);
    }

    protected Grid grid;

    public double getVisionRadius() {
        return getParam("radius_vision_agents");
    }

    protected abstract boolean isTarget(Entity entity);
    protected abstract boolean isThreat(Entity entity);

    protected double[] getVisionData() {
        int radius = (int) getVisionRadius();
        double[] vision = new double[8]; 
        int index = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                vision[index] = scanDirection(dx, dy, radius);
                index++;
            }
        }
        return vision;
    }

    private double scanDirection(int dx, int dy, int radius) {
        if (grid == null) return 0.0;
        for (int i = 1; i <= radius; i++) {
            int checkX = getX() + dx * i;
            int checkY = getY() + dy * i;
            List<Entity> entities = grid.getEntitiesAt(checkX, checkY);
            for (Entity e : entities) {
                if (isTarget(e)) return 1.0 - ((double) i / (radius + 1));
                if (isThreat(e)) return -1.0 + ((double) i / (radius + 1));
            }
        }
        return 0.0;
    }

    public abstract void move();
    public abstract void eat();
    public abstract void dead();
    public abstract boolean findingFood();

}
