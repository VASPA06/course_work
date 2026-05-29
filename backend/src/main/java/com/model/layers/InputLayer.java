package com.model.layers;

import com.model.matrix.Matrix;

public class InputLayer extends Layer{
    private final Matrix input;
    public InputLayer(Matrix input) {
        super(input.getCountCols());
        this.input = input;
    }
    @Override
    public Matrix predict(Matrix X) {
        return X;
    }

    public Matrix getInput() {
        return input;
    }
}
