package multiplier;

import java.util.concurrent.RecursiveAction;
import model.Matrix;

public class MatrixMultiplyTask extends RecursiveAction {

    private final Matrix a;
    private final Matrix b;
    private final Matrix result;
    private final int startRow;
    private final int endRow;
    private final int threshold;

    public MatrixMultiplyTask(
            Matrix a,
            Matrix b,
            Matrix result,
            int startRow,
            int endRow,
            int threshold) {
        if (a == null || b == null || result == null) {
            throw new IllegalArgumentException("Matrices cannot be null");
        }
        if (threshold <= 0) {
            throw new IllegalArgumentException("Threshold must be positive");
        }
        if (startRow < 0 || endRow < startRow || endRow > a.getRowCount()) {
            throw new IllegalArgumentException("Invalid row range: [" + startRow + ", " + endRow + ")");
        }

        this.a = a;
        this.b = b;
        this.result = result;
        this.startRow = startRow;
        this.endRow = endRow;
        this.threshold = threshold;
    }

    @Override
    protected void compute() {
        int rows = endRow - startRow;
        if (rows <= threshold) {
            int colsA = a.getColCount();
            int colsB = b.getColCount();

            for (int i = startRow; i < endRow; i++) {
                for (int j = 0; j < colsB; j++) {
                    int sum = 0;
                    for (int k = 0; k < colsA; k++) {
                        sum += a.get(i, k) * b.get(k, j);
                    }
                    result.set(i, j, sum);
                }
            }
            return;
        }

        int mid = startRow + rows / 2;
        MatrixMultiplyTask left = new MatrixMultiplyTask(a, b, result, startRow, mid, threshold);
        MatrixMultiplyTask right = new MatrixMultiplyTask(a, b, result, mid, endRow, threshold);

        invokeAll(left, right);
    }
}
