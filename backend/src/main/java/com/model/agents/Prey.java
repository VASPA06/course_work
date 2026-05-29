package com.model.agents;

import com.model.matrix.Matrix;
import com.model.ml.neuron_network.NeuronNetwork;
import com.model.grid.Entity;
import java.util.List;
import java.util.Map;

public class Prey extends Agent {

    private static final String HUNGER = "hunger_agents";
    private static final String LIFETIME = "lifetime_agents";
    private static final String RADIUS_VISION = "radius_vision_agents";
    private static final String SPEED = "speed_agents";
    
    private final int foodCode;

    public Prey(int entityCode, NeuronNetwork brain, int seed, Map<String, Double> config, int foodCode) {
        super(entityCode, brain, seed, config);
        this.foodCode = foodCode;
    }

    @Override
    public void setRules(Map<String, Double> params) {
        params.put(HUNGER, getConfigParamAgent() != null ? getConfigParamAgent().getOrDefault(HUNGER, 100.0) : 100.0);
        params.put(LIFETIME, (getConfigParamAgent() != null ? getConfigParamAgent().getOrDefault(LIFETIME, 1000.0) : 1000.0) + (getRandom().nextGaussian() * 20));
        params.put(RADIUS_VISION, getConfigParamAgent() != null ? getConfigParamAgent().getOrDefault(RADIUS_VISION, 5.0) : 5.0);
        params.put(SPEED, getConfigParamAgent() != null ? getConfigParamAgent().getOrDefault(SPEED, 1.0) : 1.0);
    }

    @Override
    protected boolean isTarget(Entity entity) {
        return entity.getEntityCode() == foodCode && !(entity instanceof Agent);
    }

    @Override
    protected boolean isThreat(Entity entity) {
        return entity instanceof Predator;
    }

    @Override
    public void move() {
        double speedParam = getParam("speed_agents");
        int maxSpeed = (int) Math.round(speedParam > 0 ? speedParam : 1.0);
        for (int s = 1; s <= maxSpeed; s++) {
            if (s > 1 && getRandom().nextDouble() >= 0.45) {
                break;
            }
            double[] vision = getVisionData();
            Matrix input = new Matrix(new double[][]{
                    {vision[0]}, {vision[1]}, {vision[2]}, {vision[3]},
                    {vision[4]}, {vision[5]}, {vision[6]}, {vision[7]}
            });
            Matrix output = brain.forward(input);
            double[][] data = output.getData();

            int bestDirection = 0;
            double maxVal = data[0][0];
            for (int j = 1; j < Math.min(data.length, 4); j++) {
                if (data[j][0] > maxVal) {
                    maxVal = data[j][0];
                    bestDirection = j;
                }
            }

            int dx = 0;
            int dy = 0;
            switch (bestDirection) {
                case 0 -> dy = -1;
                case 1 -> dy = 1;
                case 2 -> dx = -1;
                case 3 -> dx = 1;
            }
            setCoordinates(getX() + dx, getY() + dy);
        }
    }

    @Override
    public void eat() {
        if (grid == null) return;
        List<Entity> entities = grid.getEntitiesAt(getX(), getY());
        Entity foodToRemove = null;
        for (Entity e : entities) {
            if (e.getEntityCode() == foodCode && !(e instanceof Agent)) {
                foodToRemove = e;
                break;
            }
        }
        if (foodToRemove != null) {
            grid.removeEntity(foodToRemove);
            double maxHunger = getConfigParamAgent() != null ? getConfigParamAgent().getOrDefault(HUNGER, 100.0) : 100.0;
            paramsAgent.put(HUNGER, maxHunger);
        }
    }

    @Override
    public void dead() {
        if (grid != null) {
            grid.removeEntity(this);
        }
    }

    @Override
    public boolean findingFood() {
        return false;
    }
}
