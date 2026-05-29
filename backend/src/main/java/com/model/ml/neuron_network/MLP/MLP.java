package com.model.ml.neuron_network.MLP;

import com.model.layers.GeneticLayerOperator;
import com.model.layers.Layer;
import com.model.matrix.Matrix;
import com.model.ml.neuron_network.ActivationType;
import com.model.ml.neuron_network.NeuronNetwork;
import lombok.Getter;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public class MLP extends NeuronNetwork {
    @Getter
    private final Matrix inputMatrix;
    public final int[] topology;
    public MLP(Matrix inputMatrix, int[]  topology) {
        this.topology = topology;
        int countLayers = topology.length;
        int inputDim = inputMatrix.getCountRows();
        if (countLayers < 2) {
            throw new IllegalArgumentException("Количество слоев не может быть меньше 2");
        }
        this.inputMatrix = inputMatrix;
        layers = new LinkedHashMap<>();
        layers.put("input", LayerFactory(inputMatrix));
        int currentDim = inputDim;
        for (int i = 0; i < countLayers; i++) {
            int unitsInLayer = topology[i];
            ActivationType type;
            if (i == countLayers - 1) {
                type = ActivationType.SIGMOID;
            } else {
                type = ActivationType.RELU;
            }
            layers.put("layer_" + i, LayerFactory(unitsInLayer, currentDim, type));
            currentDim = unitsInLayer;
        }
    }

    public int getCountLayers() {
        return topology.length + 1;
    }

    @Override
    public Matrix forward(Matrix input) {
        Matrix result = input;
        for (Layer layer : layers.values()) {
            result = layer.predict(result);
        }
        return result;
    }
    public void crossoverAndMutate(NeuronNetwork parent2, double alpha, double mutationStrength) {
        Iterator<Layer> iter1 = this.layers.values().iterator();
        Iterator<Layer> iter2 = parent2.getLayers().values().iterator();
        while (iter1.hasNext() && iter2.hasNext()) {
            Layer l1 = iter1.next();
            Layer l2 = iter2.next();
            if (l1 instanceof GeneticLayerOperator op1 && l2 instanceof GeneticLayerOperator op2) {
                op1.mutateCrossover(op2, alpha);
                op1.applyMutation(mutationStrength);
            }
        }
    }
}
