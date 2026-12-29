/******************************************************************************
 *  Compilation:  javac GaussJordanElimination.java
 *  Execution:    java GaussJordanElimination n
 *  Dependencies: StdOut.java
 *
 *  Finds a solution to Ax = b using Gauss-Jordan elimination with partial
 *  pivoting. If no solution exists, finds a solution to yA = 0, yb != 0,
 *  which serves as a certificate of infeasibility.
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

/**
 *  The {@code GaussJordanElimination} data type provides methods
 *  to solve a linear system of equations <em>Ax</em> = <em>b</em>,
 *  where <em>A</em> is an <em>n</em>-by-<em>n</em> matrix
 *  and <em>b</em> is a length <em>n</em> vector.
 *  If no solution exists, it finds a solution <em>y</em> to
 *  <em>yA</em> = 0, <em>yb</em> &ne; 0,
 *  which serves as a certificate of infeasibility.
 *  <p>
 *  This implementation uses Gauss-Jordan elimination with partial pivoting.
 *  See {@link GaussianElimination} for an implementation that uses
 *  Gaussian elimination (but does not provide the certificate of infeasibility).
 *  For an industrial-strength numerical linear algebra library,
 *  see <a href = "http://math.nist.gov/javanumerics/jama/">JAMA</a>.
 *  <p>
 *  This implementation uses partial pivoting and an absolute tolerance of
 *  10<sup>&minus;8</sup> when selecting pivots and testing feasibility.
 *  Rescaling an equation can therefore change whether the system is
 *  reported as feasible, even when all arithmetic is exact.
 *  <p>
 *  For additional documentation, see
 *  <a href="https://algs4.cs.princeton.edu/99scientific">Section 9.9</a>
 *  <i>Algorithms, 4th Edition</i> by Robert Sedgewick and Kevin Wayne.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public class GaussJordanElimination {
    private static final double EPSILON = 1e-8;

    private final int n;      // n-by-n system
    private double[][] a;     // n-by-(n+n+1) augmented matrix
    private final int[] pivotColumn;
    private int rank;

    // Gauss-Jordan elimination with partial pivoting
    /**
     * Solves the linear system of equations <em>Ax</em> = <em>b</em>,
     * where <em>A</em> is an <em>n</em>-by-<em>n</em> matrix and <em>b</em>
     * is a length <em>n</em> vector.
     *
     * @param  A the <em>n</em>-by-<em>n</em> constraint matrix
     * @param  b the length <em>n</em> right-hand-side vector
     * @throws IllegalArgumentException if {@code A}, {@code b}, or any row
     *         of {@code A} is null, if {@code A} is not square, or if its
     *         number of rows differs from the length of {@code b}
     * @throws IllegalArgumentException if any entry of {@code A} or {@code b}
     *         is NaN or infinite
     */
    public GaussJordanElimination(double[][] A, double[] b) {
        if (A == null || b == null) {
            throw new IllegalArgumentException("A and b must be non-null");
        }
        n = b.length;
        if (A.length != n) {
            throw new IllegalArgumentException("number of rows of A must equal length of b");
        }
        for (int i = 0; i < n; i++) {
            if (A[i] == null || A[i].length != n) {
                throw new IllegalArgumentException("A must be square");
            }
        }

        // build augmented matrix
        a = new double[n][n+n+1];
        pivotColumn = new int[n];

        for (int i = 0; i < A.length; i++) {
            for (int j = 0; j < n; j++) {
                if (!Double.isFinite(A[i][j])) {
                    throw new IllegalArgumentException("matrix coefficients must be finite");
                }
                a[i][j] = A[i][j];
            }
        }

        // only needed if you want to find certificate of infeasibility (or compute inverse)
        for (int i = 0; i < n; i++)
            a[i][n+i] = 1.0;

        for (int i = 0; i < n; i++) {
            if (!Double.isFinite(b[i])) {
                throw new IllegalArgumentException("right-hand side must be finite");
            }
            a[i][n+n] = b[i];
        }

        solve();

        assert certifySolution(A, b);
    }

    private void solve() {
        // Gauss-Jordan elimination
        for (int col = 0; col < n && rank < n; col++) {

            // find pivot row using partial pivoting
            int best = rank;
            for (int i = rank + 1; i < n; i++) {
                if (Math.abs(a[i][col]) > Math.abs(a[best][col])) best = i;
            }

            // singular or nearly singular
            if (Math.abs(a[best][col]) <= EPSILON) continue;

            swap(rank, best);
            pivot(rank, col);
            pivotColumn[rank] = col;
            rank++;
        }
    }

    // swap row1 and row2
    private void swap(int row1, int row2) {
        double[] temp = a[row1];
        a[row1] = a[row2];
        a[row2] = temp;
    }


    // pivot on entry (row, col) using Gauss-Jordan elimination
    private void pivot(int row, int col) {
        double divisor = a[row][col];

        // Eliminate this variable from every other equation.
        // Apply the same row operations to the identity block and RHS.
        for (int i = 0; i < n; i++) {
            if (i == row) continue;
            double alpha = a[i][col] / divisor;
            for (int j = 0; j <= 2 * n; j++) {
                if (j != col) a[i][j] -= alpha * a[row][j];
            }
            a[i][col] = 0.0;
        }

        // Normalize the pivot row.
        for (int j = 0; j <= 2 * n; j++) {
            if (j != col) a[row][j] /= divisor;
        }
        a[row][col] = 1.0;
    }

    private int infeasibleRow() {
        for (int row = rank; row < n; row++) {
            if (Math.abs(a[row][2 * n]) > EPSILON) return row;
        }
        return -1;
    }

    /**
     * Returns true if there exists a solution to the linear system of
     * equations <em>Ax</em> = <em>b</em>.
     *
     * @return {@code true} if there exists a solution to the linear system
     *         of equations <em>Ax</em> = <em>b</em>; {@code false} otherwise
     */
    public boolean isFeasible() {
        return infeasibleRow() == -1;
    }

    /**
     * Returns a solution to the linear system of equations <em>Ax</em> = <em>b</em>.
     *
     * @return a solution <em>x</em> to the linear system of equations
     *         <em>Ax</em> = <em>b</em>; {@code null} if no such solution
     */
    public double[] primal() {
        if (!isFeasible()) return null;

        double[] x = new double[n];  // free variables stay zero
        for (int row = 0; row < rank; row++) {
            x[pivotColumn[row]] = a[row][2 * n];
        }
        return x;
    }

    /**
     * Returns a solution to the linear system of equations <em>yA</em> = 0,
     * <em>yb</em> &ne; 0.
     *
     * @return a solution <em>y</em> to the linear system of equations
     *         <em>yA</em> = 0, <em>yb</em> &ne; 0; {@code null} if no such solution
     */
    public double[] dual() {
        int row = infeasibleRow();
        if (row == -1) return null;

        // The transformed identity block records the combination of equations.
        double[] y = new double[n];
        for (int j = 0; j < n; j++) {
            y[j] = a[row][n + j];
        }
        return y;
    }


    // print the tableaux
    private void show() {
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                StdOut.printf("%8.3f ", a[i][j]);
            }
            StdOut.printf("| ");
            for (int j = n; j < n+n; j++) {
                StdOut.printf("%8.3f ", a[i][j]);
            }
            StdOut.printf("| %8.3f\n", a[i][n+n]);
        }
        StdOut.println();
    }


    // check that Ax = b or yA = 0, yb != 0
    private boolean certifySolution(double[][] A, double[] b) {

        // check that Ax = b
        if (isFeasible()) {
            double[] x = primal();
            for (int i = 0; i < n; i++) {
                double sum = 0.0;
                for (int j = 0; j < n; j++) {
                    sum += A[i][j] * x[j];
                }
                if (Math.abs(sum - b[i]) > EPSILON) {
                    StdOut.println("not feasible");
                    StdOut.printf("b[%d] = %8.3f, sum = %8.3f\n", i, b[i], sum);
                    return false;
                }
            }
            return true;
        }

        // or that yA = 0, yb != 0
        else {
            double[] y = dual();
            for (int j = 0; j < n; j++) {
                double sum = 0.0;
                for (int i = 0; i < n; i++) {
                    sum += A[i][j] * y[i];
                }
                if (Math.abs(sum) > EPSILON) {
                    StdOut.println("invalid certificate of infeasibility");
                    StdOut.printf("sum = %8.3f\n", sum);
                    return false;
                }
            }
            double sum = 0.0;
            for (int i = 0; i < n; i++) {
                sum += y[i] * b[i];
            }
            if (Math.abs(sum) < EPSILON) {
                StdOut.println("invalid certificate of infeasibility");
                StdOut.printf("yb  = %8.3f\n", sum);
                return false;
            }
            return true;
        }
    }


    private static void test(String name, double[][] A, double[] b) {
        StdOut.println("----------------------------------------------------");
        StdOut.println(name);
        StdOut.println("----------------------------------------------------");
        GaussJordanElimination gaussian = new GaussJordanElimination(A, b);
        if (gaussian.isFeasible()) {
            StdOut.println("Solution to Ax = b");
            double[] x = gaussian.primal();
            for (int i = 0; i < x.length; i++) {
                StdOut.printf("%10.6f\n", x[i]);
            }
        }
        else {
            StdOut.println("Certificate of infeasibility");
            double[] y = gaussian.dual();
            for (int j = 0; j < y.length; j++) {
                StdOut.printf("%10.6f\n", y[j]);
            }
        }
        StdOut.println();
        StdOut.println();
    }


    // 3-by-3 nonsingular system
    private static void test1() {
        double[][] A = {
            { 0, 1,  1 },
            { 2, 4, -2 },
            { 0, 3, 15 }
        };
        double[] b = { 4, 2, 36 };
        test("test 1", A, b);
    }

    // 3-by-3 nonsingular system
    private static void test2() {
        double[][] A = {
            {  1, -3,   1 },
            {  2, -8,   8 },
            { -6,  3, -15 }
        };
        double[] b = { 4, -2, 9 };
        test("test 2", A, b);
    }

    // 5-by-5 singular: no solutions
    // y = [ -1, 0, 1, 1, 0 ]
    private static void test3() {
        double[][] A = {
            {  2, -3, -1,  2,  3 },
            {  4, -4, -1,  4, 11 },
            {  2, -5, -2,  2, -1 },
            {  0,  2,  1,  0,  4 },
            { -4,  6,  0,  0,  7 },
        };
        double[] b = { 4, 4, 9, -6, 5 };
        test("test 3", A, b);
    }

    // 5-by-5 singular: infinitely many solutions
    private static void test4() {
        double[][] A = {
            {  2, -3, -1,  2,  3 },
            {  4, -4, -1,  4, 11 },
            {  2, -5, -2,  2, -1 },
            {  0,  2,  1,  0,  4 },
            { -4,  6,  0,  0,  7 },
        };
        double[] b = { 4, 4, 9, -5, 5 };
        test("test 4", A, b);
    }

    // 3-by-3 singular: no solutions
    // y = [ 1, 0, 1/3 ]
    private static void test5() {
        double[][] A = {
            {  2, -1,  1 },
            {  3,  2, -4 },
            { -6,  3, -3 },
        };
        double[] b = { 1, 4, 2 };
        test("test 5", A, b);
    }

    // 3-by-3 singular: infinitely many solutions
    private static void test6() {
        double[][] A = {
            {  1, -1,  2 },
            {  4,  4, -2 },
            { -2,  2, -4 },
        };
        double[] b = { -3, 1, 6 };
        test("test 6 (infinitely many solutions)", A, b);
    }

    // The first column has no pivot; the second column fixes x[1] at 1.
    private static void test7() {
        double[][] A = {
            { 0, 1 },
            { 0, 0 }
        };
        double[] b = { 1, 0 };
        test("test 7 (2-by-2 system, no pivot in the first column)", A, b);
    }

    /**
     * Unit tests the {@code GaussJordanElimination} data type.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {

        test1();
        test2();
        test3();
        test4();
        test5();
        test6();
        test7();

        // n-by-n random system (likely full rank)
        int n = Integer.parseInt(args[0]);
        double[][] A = new double[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                A[i][j] = StdRandom.uniformInt(1000);
        double[] b = new double[n];
        for (int i = 0; i < n; i++)
            b[i] = StdRandom.uniformInt(1000);
        test("random " + n + "-by-" + n + " (likely full rank)", A, b);


        // n-by-n random system (likely infeasible)
        A = new double[n][n];
        for (int i = 0; i < n-1; i++)
            for (int j = 0; j < n; j++)
                A[i][j] = StdRandom.uniformInt(1000);
        for (int i = 0; i < n-1; i++) {
            double alpha = StdRandom.uniformInt(-5, 5);
            for (int j = 0; j < n; j++) {
                A[n-1][j] += alpha * A[i][j];
            }
        }
        b = new double[n];
        for (int i = 0; i < n; i++)
            b[i] = StdRandom.uniformInt(1000);
        test("random " + n + "-by-" + n + " (likely infeasible)", A, b);
    }

}

/******************************************************************************
 *  Copyright 2002-2025, Robert Sedgewick and Kevin Wayne.
 *
 *  This file is part of algs4.jar, which accompanies the textbook
 *
 *      Algorithms, 4th edition by Robert Sedgewick and Kevin Wayne,
 *      Addison-Wesley Professional, 2011, ISBN 0-321-57351-X.
 *      http://algs4.cs.princeton.edu
 *
 *
 *  algs4.jar is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  algs4.jar is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with algs4.jar.  If not, see http://www.gnu.org/licenses.
 ******************************************************************************/
