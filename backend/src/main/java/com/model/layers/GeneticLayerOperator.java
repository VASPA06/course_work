package com.model.layers;


import com.model.matrix.Matrix;

import java.util.Random;

public interface GeneticLayerOperator {
    public Matrix getWeights();
    public void setWeights(Matrix newWeights);
    public Matrix getBias();
    public void setBias(Matrix newBiases);
    default void mutateCrossover(GeneticLayerOperator layer2, double alpha) {
        Matrix w1 = this.getWeights();
        Matrix w2 = layer2.getWeights();
        Matrix newWeights = w1.multiply(alpha)
                .sum(w2.multiply(1.0 - alpha), false);
        Matrix b1 = this.getBias();
        Matrix b2 = layer2.getBias();
        Matrix newBiases = b1.multiply(alpha)
                .sum(b2.multiply(1.0 - alpha), false);
        this.setWeights(newWeights);
        this.setBias(newBiases);
    }
    default void applyMutation(double mutationStrength) {
        Matrix w = this.getWeights();
        Matrix b = this.getBias();
        Matrix matrixMutationsWeights = Matrix.normal(w.getCountRows(), w.getCountCols());
        Matrix matrixMutationsBias = Matrix.normal(b.getCountRows(), b.getCountCols());
        Matrix resultMatrixWeights = this.getWeights().sum(matrixMutationsWeights.multiply(mutationStrength) ,false);
        Matrix resultMatrixBias = this.getBias().sum(matrixMutationsBias.multiply(mutationStrength), false);
        this.setWeights(resultMatrixWeights);
        this.setBias(resultMatrixBias);
    }
}
