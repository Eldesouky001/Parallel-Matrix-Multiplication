
package test;

import model.Matrix;
import multiplier.MatrixMultiplier;
import multiplier.ParallelMultiplier;
import multiplier.SequentialMultiplier;

public class MatrixTest {

    public static void main(String[] args) {

        // Create two matrices
        Matrix a = Matrix.random(4, 3, 10);
        Matrix b = Matrix.random(3, 2, 20);

        // Create multipliers
        MatrixMultiplier sequential =
                new SequentialMultiplier();

        MatrixMultiplier parallel =
                new ParallelMultiplier(2, 4);

        // Perform multiplication
        Matrix sequentialResult =
                sequential.multiply(a, b);

        Matrix parallelResult =
                parallel.multiply(a, b);

        // Display results
        System.out.println("Sequential Result:");
        System.out.println(sequentialResult);

        System.out.println("\nParallel Result:");
        System.out.println(parallelResult);

        // Compare results
        System.out.println("\nResults are equal: "
                + sequentialResult.equals(parallelResult));
    }
}
