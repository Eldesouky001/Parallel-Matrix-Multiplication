package multiplier;

import java.util.concurrent.ForkJoinPool;
import model.Matrix;

public class ParallelMultiplier implements MatrixMultiplier {

    private static final int DEFAULT_THRESHOLD = 16;
    private static final int DEFAULT_PARALLELISM =
            Runtime.getRuntime().availableProcessors();

    private final int threshold;
    private final int parallelism;

    public ParallelMultiplier() {
        this(DEFAULT_THRESHOLD, DEFAULT_PARALLELISM);
    }

    public ParallelMultiplier(int threshold, int parallelism) {
        if (threshold <= 0) {
            throw new IllegalArgumentException("Threshold must be positive");
        }
        if (parallelism <= 0) {
            throw new IllegalArgumentException("Parallelism must be positive");
        }
        this.threshold = threshold;
        this.parallelism = parallelism;
    }

    @Override
    public Matrix multiply(Matrix a, Matrix b) {
        if (a == null || b == null) {
            throw new IllegalArgumentException("Matrices cannot be null");
        }
        if (a.getColCount() != b.getRowCount()) {
            throw new IllegalArgumentException("Matrix dimensions are not compatible");
        }

        Matrix result = Matrix.zeros(a.getRowCount(), b.getColCount());

        try (ForkJoinPool pool = new ForkJoinPool(parallelism)) {
            MatrixMultiplyTask task = new MatrixMultiplyTask(
                    a,
                    b,
                    result,
                    0,
                    a.getRowCount(),
                    threshold
            );
            pool.invoke(task);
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
