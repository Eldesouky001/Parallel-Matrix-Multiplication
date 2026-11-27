package model;

import java.util.Arrays;
import java.util.Random;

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
        validateIndex(row, col);
        return data[row][col];
    }

    public void set(int row, int col, int value) {
        validateIndex(row, col);
        data[row][col] = value;
    }

    private void validateIndex(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            throw new IndexOutOfBoundsException(
                "Index (" + row + ", " + col + ") out of bounds for " + rows + "x" + cols
            );
        }
    }

    public static Matrix zeros(int rows, int cols) {
        return new Matrix(rows, cols);
    }

    public static Matrix identity(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Invalid matrix size");
        }
        Matrix matrix = new Matrix(size, size);
        for (int i = 0; i < size; i++) {
            matrix.set(i, i, 1);
        }
        return matrix;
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

    public static Matrix random(int rows, int cols) {
        return random(rows, cols, System.nanoTime());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Matrix)) {
            return false;
        }

        Matrix other = (Matrix) obj;
        return this.rows == other.rows
                && this.cols == other.cols
                && Arrays.deepEquals(this.data, other.data);
    }

    @Override
    public int hashCode() {
        int result = Integer.hashCode(rows);
        result = 31 * result + Integer.hashCode(cols);
        result = 31 * result + Arrays.deepHashCode(data);
        return result;
    }

    @Override
    public String toString() {
        return Arrays.deepToString(data);
    }
}
