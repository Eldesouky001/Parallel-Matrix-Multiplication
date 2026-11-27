package model;

import java.util.Random;
import java.util.Arrays;


public class Matrix {

    private final int rows;
    private final int cols;
    private final int[][] data;


    public Matrix(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Invalid matrix dimensions");
        }

        this.rows = rows;
        this.cols = cols;
        this.data = new int[rows][cols];
    }

    
    public int getRowCount() {
        return rows;
    }

    public int getColCount() {
        return cols;
    }

    
    public int get(int row, int col) {
        return data[row][col];
    }

   
    public void set(int row, int col, int value) {
        data[row][col] = value;
    }

    public static Matrix random(int rows, int cols, long seed) {
        Matrix matrix = new Matrix(rows, cols);
        Random random = new Random(seed);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                matrix.set(i, j, random.nextInt(10));
            }
        }

        return matrix;
    }

  
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Matrix)) {
            return false;
        }

        Matrix other = (Matrix) obj;
        return Arrays.deepEquals(data, other.data);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(data);
    }

  
    @Override
    public String toString() {
        return Arrays.deepToString(data);
    }
}