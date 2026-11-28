package test;

import model.Matrix;
import multiplier.*;
import java.util.Arrays;

public class ParallelMultiplierTest {

    static int[] T = {1, 2, 4, 8, 16};
    static int[] P = {1, 2, 4};
    static int passed = 0;
    static MatrixMultiplier seq = new SequentialMultiplier();

    public static void main(String[] args) {
        randomSizes();
        edgeCases();
        thresholds();
        parallelism();
        races();
        large();
        System.out.println("passed checks: " + passed);
        bench();
    }

    static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError(msg);
        passed++;
    }

    // random matrices with different sizes, parallel result must equal sequential
    static void randomSizes() {
        int[][] s = {{1,1,1},{2,3,4},{5,5,5},{10,7,13},{33,17,29},{64,64,64},{100,50,75},{128,128,128}};
        long seed = 1;
        for (int[] x : s) {
            Matrix a = Matrix.random(x[0], x[1], seed++);
            Matrix b = Matrix.random(x[1], x[2], seed++);
            check(new ParallelMultiplier(4, 4).multiply(a, b).equals(seq.multiply(a, b)),
                    "random size mismatch " + Arrays.toString(x));
        }
    }

    // 1xN, Nx1, identity, zero, invalid inputs and bad constructor args
    static void edgeCases() {
        MatrixMultiplier par = new ParallelMultiplier(1, 4);
        int n = 7;
        Matrix row = Matrix.random(1, n, 5L);
        Matrix col = Matrix.random(n, 1, 6L);

        Matrix dot = par.multiply(row, col);
        int sum = 0;
        for (int k = 0; k < n; k++) sum += row.get(0, k) * col.get(k, 0);
        check(dot.getRowCount() == 1 && dot.getColCount() == 1 && dot.get(0, 0) == sum, "1xN * Nx1");

        Matrix outer = par.multiply(col, row);
        check(outer.getRowCount() == n && outer.getColCount() == n, "Nx1 * 1xN dims");
        check(outer.equals(seq.multiply(col, row)), "Nx1 * 1xN values");

        Matrix a = Matrix.random(6, 6, 77L);
        Matrix id = Matrix.identity(6), z = Matrix.zeros(6, 6);
        check(par.multiply(a, id).equals(a), "A*I");
        check(par.multiply(id, a).equals(a), "I*A");
        check(par.multiply(a, z).equals(z), "A*0");
        check(par.multiply(z, a).equals(z), "0*A");

        Matrix w = Matrix.random(1, 50, 8L), t = Matrix.random(50, 20, 9L);
        check(par.multiply(w, t).equals(seq.multiply(w, t)), "1x50 * 50x20");

        Matrix[][] bad = {{new Matrix(2, 3), new Matrix(4, 2)}, {null, new Matrix(2, 2)}, {new Matrix(2, 2), null}};
        for (Matrix[] pair : bad) {
            boolean caught = false;
            try { par.multiply(pair[0], pair[1]); }
            catch (IllegalArgumentException e) { caught = true; }
            check(caught, "should throw on bad input");
        }

        int[][] badArgs = {{0, 4}, {-1, 4}, {4, 0}, {4, -1}};
        for (int[] ba : badArgs) {
            boolean caught = false;
            try { new ParallelMultiplier(ba[0], ba[1]); }
            catch (IllegalArgumentException e) { caught = true; }
            check(caught, "ctor should throw " + ba[0] + "," + ba[1]);
        }
    }

    // same multiplication with threshold 1, 2, 4, 8, 16 (and one bigger than the rows)
    static void thresholds() {
        Matrix a = Matrix.random(50, 40, 123L), b = Matrix.random(40, 30, 456L);
        Matrix exp = seq.multiply(a, b);
        for (int t : T)
            check(new ParallelMultiplier(t, 4).multiply(a, b).equals(exp), "threshold " + t);
        check(new ParallelMultiplier(1000, 4).multiply(a, b).equals(exp), "threshold 1000");
    }

    // parallelism 1, 2, 4 combined with every threshold value
    static void parallelism() {
        Matrix a = Matrix.random(40, 40, 11L), b = Matrix.random(40, 40, 22L);
        Matrix exp = seq.multiply(a, b);
        for (int p : P)
            for (int t : T)
                check(new ParallelMultiplier(t, p).multiply(a, b).equals(exp), "t=" + t + " p=" + p);
    }

    // run many times with a tiny threshold to catch any race condition
    static void races() {
        Matrix a = Matrix.random(80, 60, 1001L), b = Matrix.random(60, 70, 2002L);
        Matrix exp = seq.multiply(a, b);
        ParallelMultiplier shared = new ParallelMultiplier(2, 4);
        for (int i = 0; i < 200; i++) {
            check(new ParallelMultiplier(1, 4).multiply(a, b).equals(exp), "race? run " + i);
            check(shared.multiply(a, b).equals(exp), "shared instance run " + i);
        }
        check(a.equals(Matrix.random(80, 60, 1001L)) && b.equals(Matrix.random(60, 70, 2002L)), "inputs changed");
    }

    // bigger 400x400 matrices, correctness only
    static void large() {
        Matrix a = Matrix.random(400, 400, 7L), b = Matrix.random(400, 400, 8L);
        check(new ParallelMultiplier(16, 4).multiply(a, b).equals(seq.multiply(a, b)), "400x400");
    }

    static double time(MatrixMultiplier m, Matrix a, Matrix b) {
        m.multiply(a, b);
        m.multiply(a, b);
        double[] r = new double[5];
        for (int i = 0; i < r.length; i++) {
            long s = System.nanoTime();
            m.multiply(a, b);
            r[i] = (System.nanoTime() - s) / 1e6;
        }
        Arrays.sort(r);
        return r[2];
    }

    // prints execution time and speedup (seq time / parallel time), not pass/fail
    static void bench() {
        System.out.println("cores: " + Runtime.getRuntime().availableProcessors());
        for (int n : new int[]{200, 400, 800}) {
            Matrix a = Matrix.random(n, n, 1L), b = Matrix.random(n, n, 2L);
            double s = time(seq, a, b);
            System.out.printf("%n%dx%d seq: %.2f ms%n", n, n, s);
            for (int p : P) {
                double t = time(new ParallelMultiplier(16, p), a, b);
                System.out.printf("  threads=%d: %.2f ms, speedup %.2fx%n", p, t, s / t);
            }
        }
        Matrix a = Matrix.random(800, 800, 1L), b = Matrix.random(800, 800, 2L);
        double s = time(seq, a, b);
        System.out.println("\nthreshold effect (800x800, 4 threads)");
        for (int t : T) {
            double x = time(new ParallelMultiplier(t, 4), a, b);
            System.out.printf("  threshold=%d: %.2f ms, speedup %.2fx%n", t, x, s / x);
        }
    }
}
