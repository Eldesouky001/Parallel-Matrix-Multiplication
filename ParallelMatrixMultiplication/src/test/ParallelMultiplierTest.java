package test;

import java.util.Arrays;
import model.Matrix;
import multiplier.MatrixMultiplier;
import multiplier.ParallelMultiplier;
import multiplier.SequentialMultiplier;

public class ParallelMultiplierTest {

    private static final int[] THRESHOLDS = {1, 2, 4, 8, 16};
    private static final int[] PARALLELISM_LEVELS = {1, 2, 4};
    private static final MatrixMultiplier SEQ = new SequentialMultiplier();
    private static int passed = 0;

    public static void main(String[] args) {
        randomSizes();
        edgeCases();
        thresholds();
        parallelism();
        races();
        large();

        System.out.println("Passed checks: " + passed);
        bench();
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        passed++;
    }

    private static void randomSizes() {
        int[][] sizes = {
            {1, 1, 1},
            {2, 3, 4},
            {5, 5, 5},
            {10, 7, 13},
            {33, 17, 29},
            {64, 64, 64},
            {100, 50, 75},
            {128, 128, 128}
        };

        long seed = 1L;
        MatrixMultiplier par = new ParallelMultiplier(4, 4);

        for (int[] s : sizes) {
            Matrix a = Matrix.random(s[0], s[1], seed++);
            Matrix b = Matrix.random(s[1], s[2], seed++);
            Matrix expected = SEQ.multiply(a, b);
            Matrix actual = par.multiply(a, b);

            check(actual.equals(expected), "Random size mismatch " + Arrays.toString(s));
        }
    }

    private static void edgeCases() {
        MatrixMultiplier par = new ParallelMultiplier(1, 4);
        int n = 7;
        Matrix row = Matrix.random(1, n, 5L);
        Matrix col = Matrix.random(n, 1, 6L);

        Matrix dot = par.multiply(row, col);
        int expectedDot = 0;
        for (int k = 0; k < n; k++) {
            expectedDot += row.get(0, k) * col.get(k, 0);
        }
        check(
            dot.getRowCount() == 1 && dot.getColCount() == 1 && dot.get(0, 0) == expectedDot,
            "1xN * Nx1 failed"
        );

        Matrix outer = par.multiply(col, row);
        check(outer.getRowCount() == n && outer.getColCount() == n, "Nx1 * 1xN dimensions failed");
        check(outer.equals(SEQ.multiply(col, row)), "Nx1 * 1xN values failed");

        Matrix a = Matrix.random(6, 6, 77L);
        Matrix id = Matrix.identity(6);
        Matrix zero = Matrix.zeros(6, 6);

        check(par.multiply(a, id).equals(a), "A * I failed");
        check(par.multiply(id, a).equals(a), "I * A failed");
        check(par.multiply(a, zero).equals(zero), "A * 0 failed");
        check(par.multiply(zero, a).equals(zero), "0 * A failed");

        Matrix w = Matrix.random(1, 50, 8L);
        Matrix t = Matrix.random(50, 20, 9L);
        check(par.multiply(w, t).equals(SEQ.multiply(w, t)), "1x50 * 50x20 failed");

        Matrix[][] badInputs = {
            {new Matrix(2, 3), new Matrix(4, 2)},
            {null, new Matrix(2, 2)},
            {new Matrix(2, 2), null}
        };

        for (Matrix[] pair : badInputs) {
            boolean caught = false;
            try {
                par.multiply(pair[0], pair[1]);
            } catch (IllegalArgumentException ex) {
                caught = true;
            }
            check(caught, "Expected IllegalArgumentException for bad input");
        }

        int[][] badConstructorArgs = {
            {0, 4},
            {-1, 4},
            {4, 0},
            {4, -1}
        };

        for (int[] args : badConstructorArgs) {
            boolean caught = false;
            try {
                new ParallelMultiplier(args[0], args[1]);
            } catch (IllegalArgumentException ex) {
                caught = true;
            }
            check(caught, "Constructor should throw for " + args[0] + ", " + args[1]);
        }
    }

    private static void thresholds() {
        Matrix a = Matrix.random(50, 40, 123L);
        Matrix b = Matrix.random(40, 30, 456L);
        Matrix expected = SEQ.multiply(a, b);

        for (int t : THRESHOLDS) {
            Matrix actual = new ParallelMultiplier(t, 4).multiply(a, b);
            check(actual.equals(expected), "Threshold mismatch for " + t);
        }

        Matrix largeThresholdActual = new ParallelMultiplier(1000, 4).multiply(a, b);
        check(largeThresholdActual.equals(expected), "Threshold mismatch for 1000");
    }

    private static void parallelism() {
        Matrix a = Matrix.random(40, 40, 11L);
        Matrix b = Matrix.random(40, 40, 22L);
        Matrix expected = SEQ.multiply(a, b);

        for (int p : PARALLELISM_LEVELS) {
            for (int t : THRESHOLDS) {
                Matrix actual = new ParallelMultiplier(t, p).multiply(a, b);
                check(actual.equals(expected), "Mismatch for t=" + t + ", p=" + p);
            }
        }
    }

    private static void races() {
        Matrix a = Matrix.random(80, 60, 1001L);
        Matrix b = Matrix.random(60, 70, 2002L);
        Matrix expected = SEQ.multiply(a, b);
        MatrixMultiplier shared = new ParallelMultiplier(2, 4);

        for (int i = 0; i < 200; i++) {
            check(new ParallelMultiplier(1, 4).multiply(a, b).equals(expected), "Race check run " + i);
            check(shared.multiply(a, b).equals(expected), "Shared instance race run " + i);
        }

        check(
            a.equals(Matrix.random(80, 60, 1001L)) && b.equals(Matrix.random(60, 70, 2002L)),
            "Input matrices were modified"
        );
    }

    private static void large() {
        Matrix a = Matrix.random(400, 400, 7L);
        Matrix b = Matrix.random(400, 400, 8L);
        Matrix expected = SEQ.multiply(a, b);
        Matrix actual = new ParallelMultiplier(16, 4).multiply(a, b);

        check(actual.equals(expected), "400x400 multiplication mismatch");
    }

    private static double medianTimeMs(MatrixMultiplier multiplier, Matrix a, Matrix b) {
        // Warmup runs
        multiplier.multiply(a, b);
        multiplier.multiply(a, b);

        double[] samples = new double[5];
        for (int i = 0; i < samples.length; i++) {
            long start = System.nanoTime();
            multiplier.multiply(a, b);
            samples[i] = (System.nanoTime() - start) / 1e6;
        }
        Arrays.sort(samples);
        return samples[samples.length / 2];
    }

    private static void bench() {
        System.out.println("Available cores: " + Runtime.getRuntime().availableProcessors());

        double seq800Time = -1;
        for (int n : new int[]{200, 400, 800}) {
            Matrix a = Matrix.random(n, n, 1L);
            Matrix b = Matrix.random(n, n, 2L);
            double seqTime = medianTimeMs(SEQ, a, b);
            if (n == 800) {
                seq800Time = seqTime;
            }

            System.out.printf("%n%dx%d seq: %.2f ms%n", n, n, seqTime);
            for (int p : PARALLELISM_LEVELS) {
                double parTime = medianTimeMs(new ParallelMultiplier(16, p), a, b);
                double speedup = seqTime / parTime;
                System.out.printf("  threads=%d: %.2f ms, speedup %.2fx%n", p, parTime, speedup);
            }
        }

        if (seq800Time > 0) {
            Matrix a800 = Matrix.random(800, 800, 1L);
            Matrix b800 = Matrix.random(800, 800, 2L);
            System.out.println("\nThreshold effect (800x800, 4 threads)");
            for (int t : THRESHOLDS) {
                double parTime = medianTimeMs(new ParallelMultiplier(t, 4), a800, b800);
                double speedup = seq800Time / parTime;
                System.out.printf("  threshold=%d: %.2f ms, speedup %.2fx%n", t, parTime, speedup);
            }
        }
    }
}
