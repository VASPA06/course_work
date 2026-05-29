package com.model.layers;


import com.model.matrix.Matrix;

import java.util.function.Function;

public abstract class Layer {
    private final int units;
    protected Layer(int units)  {
        this.units = units;
    }

    public int getCountUnits() {
        return units;
    }

    public abstract Matrix predict(Matrix X);
}
