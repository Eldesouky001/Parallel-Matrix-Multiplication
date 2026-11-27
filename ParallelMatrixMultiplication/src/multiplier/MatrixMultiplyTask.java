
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

        if (threshold <= 0) {
            throw new IllegalArgumentException("Threshold must be positive");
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

        // Base Case: Calculate directly
        if (endRow - startRow <= threshold) {

            for (int i = startRow; i < endRow; i++) {
                for (int j = 0; j < b.getColCount(); j++) {

                    int sum = 0;

                    for (int k = 0; k < a.getColCount(); k++) {
                        sum += a.get(i, k) * b.get(k, j);
                    }

                    result.set(i, j, sum);
                }
            }

        } else {

            // Divide the rows into two parts
            int mid = startRow + (endRow - startRow) / 2;

            MatrixMultiplyTask left =
                    new MatrixMultiplyTask(
                            a, b, result,
                            startRow, mid, threshold);

            MatrixMultiplyTask right =
                    new MatrixMultiplyTask(
                            a, b, result,
                            mid, endRow, threshold);

            // Execute both tasks
            invokeAll(left, right);
        }
    }
}
