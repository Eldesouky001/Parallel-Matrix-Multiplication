package benchmark;

public class BenchmarkResult {

    private final String algorithmName;
    private final int rowsA;
    private final int colsA;
    private final int colsB;
    private final int threads;
    private final int threshold;
    private final double executionTimeMs; 
    private final double speedup;

    public BenchmarkResult(
            String algorithmName,
            int rowsA,
            int colsA,
            int colsB,
            int threads,
            int threshold,
            double executionTimeMs,
            double speedup) {
        this.algorithmName = algorithmName;
        this.rowsA = rowsA;
        this.colsA = colsA;
        this.colsB = colsB;
        this.threads = threads;
        this.threshold = threshold;
        this.executionTimeMs = executionTimeMs;
        this.speedup = speedup;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public int getRowsA() {
        return rowsA;
    }

    public int getColsA() {
        return colsA;
    }

    public int getColsB() {
        return colsB;
    }

    public String getDimensionsLabel() {
        return rowsA + "x" + colsA + " * " + colsA + "x" + colsB;
    }

    public int getThreads() {
        return threads;
    }

    public int getThreshold() {
        return threshold;
    }

    public double getExecutionTimeMs() {
        return executionTimeMs;
    }

    public double getSpeedup() {
        return speedup;
    }
}
