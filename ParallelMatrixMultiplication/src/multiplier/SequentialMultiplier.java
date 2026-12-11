
package multiplier;

import model.Matrix;

public class SequentialMultiplier implements MatrixMultiplier {

    @Override
    public Matrix multiply(Matrix a, Matrix b) {

        if (a == null || b == null) {
            throw new IllegalArgumentException("Matrices cannot be null");
        }

        if (a.getColCount() != b.getRowCount()) {
            throw new IllegalArgumentException(
                "Incompatible matrix dimensions"
            );
        }

        int m = a.getRowCount();
        int n = a.getColCount();
        int p = b.getColCount();

        
        Matrix c = new Matrix(m, p);

     
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < p; j++) {

                int sum = 0;

                for (int k = 0; k < n; k++) {
                    sum += a.get(i, k) * b.get(k, j);
                }

                c.set(i, j, sum);
            }
        }

        return c;
    }
}