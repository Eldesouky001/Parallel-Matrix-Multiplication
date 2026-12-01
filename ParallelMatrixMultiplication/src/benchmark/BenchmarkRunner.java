package benchmark;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.Matrix;
import multiplier.MatrixMultiplier;
import multiplier.ParallelMultiplier;
import multiplier.SequentialMultiplier;

public class BenchmarkRunner {

    private final int warmupRuns;
    private final int measuredRuns;

    public BenchmarkRunner() {
        this(2, 5);
    }

    public BenchmarkRunner(int warmupRuns, int measuredRuns) {
        if (warmupRuns < 0) {
            throw new IllegalArgumentException("Warmup runs cannot be negative");
        }
        if (measuredRuns <= 0) {
            throw new IllegalArgumentException("Measured runs must be positive");
        }
        this.warmupRuns = warmupRuns;
        this.measuredRuns = measuredRuns;
    }

    public double measureMedianMs(MatrixMultiplier multiplier, Matrix a, Matrix b) {
        if (multiplier == null || a == null || b == null) {
            throw new IllegalArgumentException("Multiplier and matrices cannot be null");
        }

        for (int i = 0; i < warmupRuns; i++) {
            multiplier.multiply(a, b);
        }

        double[] samples = new double[measuredRuns];
        for (int i = 0; i < measuredRuns; i++) {
            long start = System.nanoTime();
            multiplier.multiply(a, b);
            samples[i] = (System.nanoTime() - start) / 1_000_000.0;
        }

        Arrays.sort(samples);
        int mid = samples.length / 2;
        if (samples.length % 2 == 1) {
            return samples[mid];
        }
        return (samples[mid - 1] + samples[mid]) / 2.0;
    }

    public List<BenchmarkResult> runSuite(
            int rowsA,
            int colsA,
            int colsB,
            int threshold,
            int[] threadCounts,
            long seedA,
            long seedB) {
        if (threadCounts == null || threadCounts.length == 0) {
            throw new IllegalArgumentException("Thread counts array cannot be empty");
        }

        Matrix a = Matrix.random(rowsA, colsA, seedA);
        Matrix b = Matrix.random(colsA, colsB, seedB);

        MatrixMultiplier sequential = new SequentialMultiplier();
        double seqTime = measureMedianMs(sequential, a, b);

        List<BenchmarkResult> results = new ArrayList<>();
        results.add(new BenchmarkResult(
                "Sequential",
                rowsA,
                colsA,
                colsB,
                1,
                0,
                seqTime,
                1.0
        ));

        for (int threads : threadCounts) {
            if (threads <= 0) {
                throw new IllegalArgumentException("Thread count must be positive: " + threads);
            }
            MatrixMultiplier parallel = new ParallelMultiplier(threshold, threads);
            double parTime = measureMedianMs(parallel, a, b);
            double speedup = parTime > 0 ? seqTime / parTime : 0.0;

            results.add(new BenchmarkResult(
                    "Parallel",
                    rowsA,
                    colsA,
                    colsB,
                    threads,
                    threshold,
                    parTime,
                    speedup
            ));
        }

        return results;
    }

    public void printResults(List<BenchmarkResult> results) {
        System.out.printf("%-12s %-18s %-8s %-10s %-14s %-10s%n",
                "Algorithm", "Dimensions", "Threads", "Threshold", "Time (ms)", "Speedup");
        System.out.println("----------------------------------------------------------------------------");
        for (BenchmarkResult r : results) {
            String thresholdStr = r.getThreshold() > 0 ? String.valueOf(r.getThreshold()) : "-";
            System.out.printf("%-12s %-18s %-8d %-10s %-14.2f %-9.2fx%n",
                    r.getAlgorithmName(),
                    r.getDimensionsLabel(),
                    r.getThreads(),
                    thresholdStr,
                    r.getExecutionTimeMs(),
                    r.getSpeedup());
        }
    }

    public static void main(String[] args) {
        BenchmarkRunner runner = new BenchmarkRunner(2, 5);
        int[] threads = {1, 2, 4};

        for (int size : new int[]{200, 400, 800}) {
            List<BenchmarkResult> res = runner.runSuite(size, size, size, 16, threads, 1L, 2L);
            runner.printResults(res);
            System.out.println();
        }
    }
}
