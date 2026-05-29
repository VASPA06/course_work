package com.model;

import com.model.matrix.Matrix;

import java.util.Random;

public class Main {
    public static void main(String[] args) throws Exception {
        Matrix matrix1 = createMatrix(3125);
        Matrix matrix2 = createMatrix(3125);
        Matrix matrixA = matrix1;
        System.out.println("Нажмите Enter, когда ограничите ядра в Диспетчере задач...");
        System.in.read();
        int[] qT = new int[] {2, 4, 8, 10, 12};
        for (int threads : qT) {
            System.out.println("Для количества ядер:" + threads);
            long start1 = System.currentTimeMillis();
            matrix1.sum(matrix2, false);
            long end1 = System.currentTimeMillis();
            long time1 = end1 - start1;
            System.gc();
            System.out.println("Последовательное суммирование матриц время: " + time1 + "мс");
            long start = System.currentTimeMillis();
            matrixA.sum(matrix2, true,threads);
            long end = System.currentTimeMillis();
            long time = end - start;
            System.out.println("Параллельное суммирование матриц время: " + time + "мс\n");
        }
    }
    public static Matrix createMatrix(int n) {
        double[][] items = new double[n][n];
        Random random = new Random();
        for (int i = 0; i < items.length; i++) {
            for (int j = 0; j < items[0].length; j++) {
                items[i][j] = random.nextInt();
            }
        }
        return new Matrix(items);
    }
}
