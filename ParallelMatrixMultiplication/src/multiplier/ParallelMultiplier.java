
package multiplier;

import java.util.concurrent.ForkJoinPool;
import model.Matrix;

public class ParallelMultiplier implements MatrixMultiplier {

    private final int threshold;
    private final int parallelism;

    // Default settings
    private static final int DEFAULT_THRESHOLD = 16;
    private static final int DEFAULT_PARALLELISM =
            Runtime.getRuntime().availableProcessors();

    // Default constructor
    public ParallelMultiplier() {
        this(DEFAULT_THRESHOLD, DEFAULT_PARALLELISM);
    }

    // Configurable constructor
    public ParallelMultiplier(int threshold, int parallelism) {

        if (threshold <= 0) {
            throw new IllegalArgumentException(
                    "Threshold must be positive");
        }

        if (parallelism <= 0) {
            throw new IllegalArgumentException(
                    "Parallelism must be positive");
        }

        this.threshold = threshold;
        this.parallelism = parallelism;
    }

    @Override
    public Matrix multiply(Matrix a, Matrix b) {

        // Validate input matrices
        if (a == null || b == null) {
            throw new IllegalArgumentException(
                    "Matrices cannot be null");
        }

        // Check multiplication dimensions
        if (a.getColCount() != b.getRowCount()) {
            throw new IllegalArgumentException(
                    "Matrix dimensions are not compatible");
        }

        // Create result matrix
        Matrix result = Matrix.zeros(
                a.getRowCount(),
                b.getColCount());

        // Create ForkJoinPool
        ForkJoinPool pool = new ForkJoinPool(parallelism);

        try {

            // Create the root task
            MatrixMultiplyTask task =
                    new MatrixMultiplyTask(
                            a,
                            b,
                            result,
                            0,
                            a.getRowCount(),
                            threshold);

            // Execute the task and wait for completion
            pool.invoke(task);

        } finally {
            // Close the pool
            pool.shutdown();
        }

        return result;
    }

    public int getThreshold() {
        return threshold;
    }

    public int getParallelism() {
        return parallelism;
    }
}
