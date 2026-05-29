package com.model.layers;

import com.model.matrix.Matrix;
import lombok.Getter;
import lombok.Setter;

import java.util.function.Function;
@Getter
@Setter
public class DenseLayer extends Layer implements GeneticLayerOperator  {
    private final Function<Matrix, Matrix> functionActivation;
    private Matrix weights;
    private Matrix bias;
    public DenseLayer(int units, Matrix weights, Function<Matrix, Matrix> functionActivation, Matrix bias) {
        super(units);
        this.weights = weights;
        this.bias = bias;
        this.functionActivation = functionActivation;
    }
    @Override
    public Matrix predict(Matrix X)  {
        Matrix z = weights.multiply(X, false).sum(this.bias, false);
        return functionActivation.apply(z);
    }
}
