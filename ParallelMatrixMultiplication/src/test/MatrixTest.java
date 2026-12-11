package test;

import model.Matrix;
import multiplier.MatrixMultiplier;
import multiplier.ParallelMultiplier;
import multiplier.SequentialMultiplier;

public class MatrixTest {

    public static void main(String[] args) {
        MatrixMultiplier sequential = new SequentialMultiplier();
        MatrixMultiplier parallel = new ParallelMultiplier(2, 4);

        runAllTests(sequential);
        runAllTests(parallel);
        testParallelAgainstSequential();

        System.out.println("All sequential & parallel matrix tests passed successfully!");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void runAllTests(MatrixMultiplier multiplier) {
        testSquareMatrices(multiplier);
        testNonSquareMatrices(multiplier);
        testRowAndColumnVectors(multiplier);
        testIdentityAndZeroMatrices(multiplier);
        testInvalidDimensions(multiplier);
    }

    private static void testSquareMatrices(MatrixMultiplier multiplier) {
        Matrix a = new Matrix(3, 3);
        Matrix b = new Matrix(3, 3);
        Matrix expected = new Matrix(3, 3);

        int[][] aData = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9}
        };

        int[][] bData = {
            {9, 8, 7},
            {6, 5, 4},
            {3, 2, 1}
        };

        int[][] expectedData = {
            {30, 24, 18},
            {84, 69, 54},
            {138, 114, 90}
        };

        fillMatrix(a, aData);
        fillMatrix(b, bData);
        fillMatrix(expected, expectedData);

        Matrix actual = multiplier.multiply(a, b);
        check(actual.equals(expected), "Square matrix test failed");
        System.out.println("PASS: " + multiplier.getClass().getSimpleName()
                + " square 3x3 result = " + actual);

        checkKnownProduct(multiplier, "square 2x2",
                new int[][]{{1, 2}, {3, 4}},
                new int[][]{{5, 6}, {7, 8}},
                new int[][]{{19, 22}, {43, 50}});
    }

    private static void testNonSquareMatrices(MatrixMultiplier multiplier) {
        Matrix a = Matrix.random(2, 4, 42L);
        Matrix b = Matrix.random(4, 3, 84L);

        Matrix actual = multiplier.multiply(a, b);
        check(
            actual.getRowCount() == 2 && actual.getColCount() == 3,
            "Non-square result dimensions wrong"
        );

        // Check every result element against a known mathematical result.
        checkKnownProduct(multiplier, "non-square 2x3 * 3x2",
                new int[][]{{1, 2, 3}, {4, 5, 6}},
                new int[][]{{7, 8}, {9, 10}, {11, 12}},
                new int[][]{{58, 64}, {139, 154}});

        // Three output rows force a split with the test threshold of 2.
        checkKnownProduct(multiplier, "non-square 3x2 * 2x4",
                new int[][]{{1, 2}, {3, 4}, {5, 6}},
                new int[][]{{1, 2, 3, 4}, {5, 6, 7, 8}},
                new int[][]{{11, 14, 17, 20}, {23, 30, 37, 44}, {35, 46, 57, 68}});
    }

    private static void checkKnownProduct(MatrixMultiplier multiplier, String label,
            int[][] aData, int[][] bData, int[][] expectedData) {
        Matrix a = new Matrix(aData.length, aData[0].length);
        Matrix b = new Matrix(bData.length, bData[0].length);
        Matrix expected = new Matrix(expectedData.length, expectedData[0].length);
        fillMatrix(a, aData);
        fillMatrix(b, bData);
        fillMatrix(expected, expectedData);

        Matrix actual = multiplier.multiply(a, b);
        check(actual.equals(expected), label + " values or dimensions failed");
        System.out.println("PASS: " + multiplier.getClass().getSimpleName()
                + " " + label + " result = " + actual);
    }

    private static void testRowAndColumnVectors(MatrixMultiplier multiplier) {
        Matrix rowVec = Matrix.random(1, 5, 10L);
        Matrix colVec = Matrix.random(5, 1, 20L);

        Matrix product1x1 = multiplier.multiply(rowVec, colVec);
        Matrix product5x5 = multiplier.multiply(colVec, rowVec);

        check(
            product1x1.getRowCount() == 1 && product1x1.getColCount() == 1,
            "1x1 dimension check failed"
        );

        check(
            product5x5.getRowCount() == 5 && product5x5.getColCount() == 5,
            "5x5 dimension check failed"
        );
    }

    private static void testIdentityAndZeroMatrices(MatrixMultiplier multiplier) {
        Matrix a = Matrix.random(4, 4, 99L);
        Matrix identity = Matrix.identity(4);
        Matrix zero = Matrix.zeros(4, 4);

        Matrix withIdentity = multiplier.multiply(a, identity);
        Matrix withZero = multiplier.multiply(a, zero);

        check(withIdentity.equals(a), "Identity multiplication failed");
        check(withZero.equals(zero), "Zero multiplication failed");
    }

    private static void testInvalidDimensions(MatrixMultiplier multiplier) {
        Matrix a = new Matrix(2, 3);
        Matrix b = new Matrix(4, 2);

        boolean caught = false;
        try {
            multiplier.multiply(a, b);
        } catch (IllegalArgumentException ex) {
            caught = true;
        }

        check(caught, "Expected IllegalArgumentException for incompatible dimensions");
    }

    private static void testParallelAgainstSequential() {
        Matrix a = Matrix.random(4, 3, 10L);
        Matrix b = Matrix.random(3, 2, 20L);

        MatrixMultiplier sequential = new SequentialMultiplier();
        MatrixMultiplier parallel = new ParallelMultiplier(2, 4);

        Matrix sequentialResult = sequential.multiply(a, b);
        Matrix parallelResult = parallel.multiply(a, b);

        check(
            sequentialResult.equals(parallelResult),
            "Parallel result does not match Sequential result"
        );
    }

    private static void fillMatrix(Matrix target, int[][] values) {
        for (int i = 0; i < values.length; i++) {
            for (int j = 0; j < values[i].length; j++) {
                target.set(i, j, values[i][j]);
            }
        }
    }
}
