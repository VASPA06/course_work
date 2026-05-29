package com.model.ml.neuron_network;


import com.model.layers.DenseLayer;
import com.model.layers.InputLayer;
import com.model.layers.Layer;
import com.model.matrix.Matrix;
import lombok.Getter;
import lombok.Setter;

import java.nio.ByteBuffer;
import java.util.Map;
import java.util.function.Function;
@Getter
@Setter
public abstract class NeuronNetwork {
    protected Map<String, Layer> layers;
    private static final Function<Double, Double> SIGMOID = (x) -> 1.0 / (1.0 + Math.exp(-x));
    private static final Function<Double, Double> RELU = ((x) -> {
        if (x > 0) {
            return x;
        }
        else {
            return (double) 0;
        }
    });
    private Function<Matrix, Matrix> expandFunction(Function<Double, Double> functionActivation) {
        return (Matrix matrix) -> {
            double[][] dataMatrix = matrix.getData();
            double[][] resultData = new double[matrix.getCountRows()][matrix.getCountCols()];
            for (int i = 0 ; i < matrix.getCountRows(); i++) {
                for (int j = 0; j < matrix.getCountCols(); j++) {
                    resultData[i][j] = functionActivation.apply(dataMatrix[i][j]);
                }
            }
            return new Matrix(resultData);
        };
    }
    public Layer LayerFactory(Matrix inputMatrix) {
        return new InputLayer(inputMatrix);
    }
    public Layer LayerFactory(int units, int inputSize, ActivationType type) {
      return switch (type) {
           case SIGMOID -> {
               var act = expandFunction(SIGMOID);
               yield new DenseLayer(
                       units,
                       Matrix.normal(units, inputSize),
                       act,
                       Matrix.zeros(units, 1)
               );
           }
           case RELU -> {
               var act = expandFunction(RELU);
               yield new DenseLayer(
                       units,
                       Matrix.normal(units, inputSize),
                       act,
                       Matrix.zeros(units, 1)
               );
           }
           default -> throw new IllegalStateException("Unexpected value: " + type);
       };
    }
    public abstract Matrix forward(Matrix input);

    public byte[] serializeWeights() {
        int totalDoubleCount = 0;
        for (Layer layer : layers.values()) {
            if (layer instanceof DenseLayer dense) {
                totalDoubleCount += dense.getWeights().getCountRows() * dense.getWeights().getCountCols();
                totalDoubleCount += dense.getBias().getCountRows() * dense.getBias().getCountCols();
            }
        }
        ByteBuffer buffer = ByteBuffer.allocate(totalDoubleCount * Double.BYTES);
        for (Layer layer : layers.values()) {
            if (layer instanceof DenseLayer dense) {
                double[][] weightData = dense.getWeights().getData();
                for (double[] row : weightData) {
                    for (double val : row) {
                        buffer.putDouble(val);
                    }
                }
                double[][] biasData = dense.getBias().getData();
                for (double[] row : biasData) {
                    for (double val : row) {
                        buffer.putDouble(val);
                    }
                }
            }
        }
        return buffer.array();
    }

    public void deserializeWeights(byte[] weightsArray) {
        if (weightsArray == null) return;
        ByteBuffer buffer = ByteBuffer.wrap(weightsArray);
        for (Layer layer : layers.values()) {
            if (layer instanceof DenseLayer dense) {
                Matrix w = dense.getWeights();
                for (int i = 0; i < w.getCountRows(); i++) {
                    for (int j = 0; j < w.getCountCols(); j++) {
                        w.getData()[i][j] = buffer.getDouble();
                    }
                }
                Matrix b = dense.getBias();
                for (int i = 0; i < b.getCountRows(); i++) {
                    for (int j = 0; j < b.getCountCols(); j++) {
                        b.getData()[i][j] = buffer.getDouble();
                    }
                }
            }
        }
    }

}
