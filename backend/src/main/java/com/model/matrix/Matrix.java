package com.model.matrix;

import java.util.Random;

public class Matrix {
    private final double[][] data;
    public Matrix(double[][] data) {
        this.data = data;
    }

    public Matrix multiply(double scalar) {
        double[][] resultMatrix = new double[this.data.length][this.data[0].length];
        for (int i = 0; i < this.data.length; i++) {
            for (int j = 0; j < this.data[0].length; j++) {
                resultMatrix[i][j] = this.data[i][j] * scalar;
            }
        }
        return new Matrix(resultMatrix);
    }

    public Matrix multiply(Matrix matrix, boolean activeMultithreading) {
        int colsMatrix1 = this.data[0].length;
        double[][] dataMatrix = matrix.getData();
        int rowsMatrix2 = dataMatrix.length;
        if (colsMatrix1 != rowsMatrix2) {
            throw new IllegalArgumentException("Столбцы и строки двух матриц не равны");
        }
        double[][] dataResultMatrix = new double[this.data.length][dataMatrix[0].length];
        if (!activeMultithreading) {
            for (int k = 0; k < colsMatrix1; k++) {
                for (int i = 0; i < this.data.length; i++) {
                    for (int j = 0; j < dataMatrix[0].length; j++) {
                        dataResultMatrix[i][j] += this.data[i][k] * dataMatrix[k][j];
                    }
                }
            }
        } else {
            int countThreads = Runtime.getRuntime().availableProcessors();
            Thread[] threads = new Thread[countThreads];
            for (int t = 0; t < countThreads; t++) {
                final int start = (this.data.length * t) / countThreads;
                final int end = (this.data.length * (t + 1)) / countThreads;
                threads[t] = new Thread(() -> {
                    for (int k = 0; k < colsMatrix1; k++) {
                        for (int i = start; i < end; i++) {
                            for (int j = 0; j < dataMatrix[0].length; j++) {
                                dataResultMatrix[i][j] += this.data[i][k] * dataMatrix[k][j];
                            }
                        }
                    }
                });
                threads[t].start();
            }
            for (Thread thread : threads) {
                try {
                    thread.join();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return new Matrix(dataResultMatrix);
    }
    public Matrix multiply(Matrix matrix, boolean activeMultithreading, int setCountThreads) {
        int colsMatrix1 = this.data[0].length;
        double[][] dataMatrix = matrix.getData();
        int rowsMatrix2 = dataMatrix.length;
        if (colsMatrix1 != rowsMatrix2) {
            throw new IllegalArgumentException("Столбцы и строки двух матриц не равны");
        }
        double[][] dataResultMatrix = new double[this.data.length][dataMatrix[0].length];
        if (!activeMultithreading) {
            for (int k = 0; k < colsMatrix1; k++) {
                for (int i = 0; i < this.data.length; i++) {
                    for (int j = 0; j < dataMatrix[0].length; j++) {
                        dataResultMatrix[i][j] += this.data[i][k] * dataMatrix[k][j];
                    }
                }
            }
        } else {
            int countThreads = setCountThreads;
            Thread[] threads = new Thread[countThreads];
            for (int t = 0; t < countThreads; t++) {
                final int start = (this.data.length * t) / countThreads;
                final int end = (this.data.length * (t + 1)) / countThreads;
                threads[t] = new Thread(() -> {
                    for (int k = 0; k < colsMatrix1; k++) {
                        for (int i = start; i < end; i++) {
                            for (int j = 0; j < dataMatrix[0].length; j++) {
                                dataResultMatrix[i][j] += this.data[i][k] * dataMatrix[k][j];
                            }
                        }
                    }
                });
                threads[t].start();
            }
            for (Thread thread : threads) {
                try {
                    thread.join();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return new Matrix(dataResultMatrix);
    }
    public Matrix sum(Matrix matrix, boolean activeMultithreading) {
        int colsMatrix1 = this.data[0].length;
        int colsMatrix2 = matrix.getData()[0].length;
        int rowsMatrix1 = this.data.length;
        int rowsMatrix2 = matrix.getData().length;
        if (rowsMatrix1 != rowsMatrix2 || colsMatrix1 != colsMatrix2) {
            throw new IllegalArgumentException("Матрицы должны быть одинакового размера");
        }
        double[][] dataMatrix = matrix.getData();
        double[][] dataResultMatrix = new double[rowsMatrix1][colsMatrix1];
        if (!activeMultithreading) {
            for (int i = 0; i < rowsMatrix1; i++) {
                for (int j = 0; j < colsMatrix1; j++) {
                    dataResultMatrix[i][j] = this.data[i][j] + dataMatrix[i][j];
                }
            }
        } else {
            int countThreads = Runtime.getRuntime().availableProcessors();
            Thread[] threads = new Thread[countThreads];
            for (int t = 0; t < countThreads; t++) {
                final int start = (this.data.length * t) / countThreads;
                final int end = (this.data.length * (t + 1)) / countThreads;
                threads[t] = new Thread(() -> {
                    for (int i = start; i < end; i++) {
                        for (int j = 0; j < this.data[0].length; j++) {
                            dataResultMatrix[i][j] = this.data[i][j] + dataMatrix[i][j];
                        }
                    }
                });
                threads[t].start();
            }
            for (Thread thread : threads) {
                try {
                    thread.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        return new Matrix(dataResultMatrix);
    }
    public Matrix sum(Matrix matrix, boolean activeMultithreading, int setCountThreads) {
        int colsMatrix1 = this.data[0].length;
        int colsMatrix2 = matrix.getData()[0].length;
        int rowsMatrix1 = this.data.length;
        int rowsMatrix2 = matrix.getData().length;
        if (rowsMatrix1 != rowsMatrix2 || colsMatrix1 != colsMatrix2) {
            throw new IllegalArgumentException("Матрицы должны быть одинакового размера");
        }
        double[][] dataMatrix = matrix.getData();
        double[][] dataResultMatrix = new double[rowsMatrix1][colsMatrix1];
        if (!activeMultithreading) {
            for (int i = 0; i < rowsMatrix1; i++) {
                for (int j = 0; j < colsMatrix1; j++) {
                    dataResultMatrix[i][j] = this.data[i][j] + dataMatrix[i][j];
                }
            }
        } else {
            int countThreads = setCountThreads;
            Thread[] threads = new Thread[countThreads];
            for (int t = 0; t < countThreads; t++) {
                final int start = (this.data.length * t) / countThreads;
                final int end = (this.data.length * (t + 1)) / countThreads;
                threads[t] = new Thread(() -> {
                    for (int i = start; i < end; i++) {
                        for (int j = 0; j < this.data[0].length; j++) {
                            dataResultMatrix[i][j] = this.data[i][j] + dataMatrix[i][j];
                        }
                    }
                });
                threads[t].start();
            }
            for (Thread thread : threads) {
                try {
                    thread.join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        return new Matrix(dataResultMatrix);
    }
    public static Matrix normal(int rows, int cols) {;
        double[][] resultMatrixData = new double[rows][cols];
        Random random = new Random();
        double stdDev = Math.sqrt(1.0 / cols);
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                resultMatrixData[i][j] = random.nextGaussian() * stdDev;
            }
        }
        return new Matrix(resultMatrixData);
    }

    public static Matrix zeros(int rows, int cols) {
        double[][] resultMatrixData = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                resultMatrixData[i][j] = 0;
            }
        }
        return new Matrix(resultMatrixData);
    }

    public static Matrix ones(int rows, int cols) {
        double[][] data = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                data[i][j] = 1.0;
            }
        }
        return new Matrix(data);
    }

    public double[] linear() {
        double[][] data = this.data;
        int cols = getCountCols();
        int rows = getCountRows();
        double[] resultVector = new double[cols * rows];
        int i = 0;
        while (i < cols * rows) {
            for(int indexRow = 0; indexRow < rows; indexRow++) {
                for(int indexCol = 0; indexCol < cols; indexCol++) {
                    resultVector[i] = data[indexRow][indexCol];
                    i++;
                }
            }
        }
        return resultVector;
    }

    public static Matrix fromArray(double[] array) {
        double[][] data = new double[array.length][1];
        for (int i = 0; i < array.length; i++) {
            data[i][0] = array[i];
        }
        return new Matrix(data);
    }

    public int getCountRows() {
        return this.data.length;
    }
    public int getCountCols() {
        return this.data[0].length;
    }
    public double[][] getData() {
        return this.data;
    }

}
