/******************************************************************************
 *  Compilation:  javac GaussianElimination.java
 *  Execution:    java GaussianElimination m n
 *  Dependencies: StdOut.java
 *
 *  Gaussian elimination with partial pivoting for m-by-n system.
 *
 *  % java GaussianElimination m n
 *  -1.000000
 *  2.000000
 *  2.000000
 *
 *  3.000000
 *  -1.000000
 *  -2.000000
 *
 *  System is infeasible
 *
 *  -6.250000
 *  -4.500000
 *  0.000000
 *  0.000000
 *  1.000000
 *
 *  System is infeasible
 *
 *  -1.375000
 *  1.625000
 *  0.000000
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;

/**
 *  The {@code GaussianElimination} data type provides methods
 *  to solve a linear system of equations <em>Ax</em> = <em>b</em>,
 *  where <em>A</em> is an <em>m</em>-by-<em>n</em> matrix
 *  and <em>b</em> is a length <em>m</em> vector.
 *  <p>
 *  This is a bare-bones implementation that uses Gaussian elimination
 *  with partial pivoting.
 *  See <a href = "https://algs4.cs.princeton.edu/99scientific/GaussianEliminationLite.java.html">GaussianEliminationLite.java</a>
 *  for a stripped-down version that assumes the matrix <em>A</em> is square
 *  and nonsingular. See {@link GaussJordanElimination} for an alternate
 *  implementation that uses Gauss-Jordan elimination.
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
public class GaussianElimination {
    private static final double EPSILON = 1.0E-8;

    private final int m;              // number of rows
    private final int n;              // number of columns
    private double[][] a;             // m-by-(n+1) augmented matrix
    private final int[] pivotColumn;  // variable solved for by each pivot row
    private int rank;

    /**
     * Solves the linear system of equations <em>Ax</em> = <em>b</em>,
     * where <em>A</em> is an <em>m</em>-by-<em>n</em> matrix and <em>b</em>
     * is a length <em>m</em> vector.
     *
     * @param  A the <em>m</em>-by-<em>n</em> constraint matrix
     * @param  b the length <em>m</em> right-hand-side vector
     * @throws IllegalArgumentException if {@code A}, {@code b}, or any row
     *         of {@code A} is null, if {@code A} has no rows, if its rows
     *         have different lengths, or if the length of {@code b} differs
     *         from the number of rows
     * @throws IllegalArgumentException if any entry of {@code A} or {@code b}
     *         is NaN or infinite
     */
    public GaussianElimination(double[][] A, double[] b) {
        if (A == null || b == null) {
            throw new IllegalArgumentException("A and b must be non-null");
        }
        m = A.length;
        if (b.length != m) throw new IllegalArgumentException("Dimensions disagree");
        if (m == 0 || A[0] == null) {
            throw new IllegalArgumentException("A must have a non-null first row");
        }
        n = A[0].length;
        for (int i = 1; i < m; i++) {
            if (A[i] == null || A[i].length != n) {
                throw new IllegalArgumentException("A must be rectangular");
            }
        }

        // build augmented matrix
        a = new double[m][n+1];
        pivotColumn = new int[Math.min(m, n)];
        for (int i = 0; i < A.length; i++) {
            for (int j = 0; j < n; j++) {
                if (!Double.isFinite(A[i][j])) {
                    throw new IllegalArgumentException("matrix coefficients must be finite");
                }
                a[i][j] = A[i][j];
            }
        }

        for (int i = 0; i < m; i++) {
            if (!Double.isFinite(b[i])) {
                throw new IllegalArgumentException("right-hand side must be finite");
            }
            a[i][n] = b[i];
        }

        forwardElimination();

        assert certifySolution(A, b);
    }

    // forward elimination
    private void forwardElimination() {
        for (int col = 0; col < n && rank < m; col++) {

            // find pivot row using partial pivoting
            int best = rank;
            for (int i = rank + 1; i < m; i++) {
                if (Math.abs(a[i][col]) > Math.abs(a[best][col])) best = i;
            }

            // Skip this column. The same row is available for the next column.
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

    // pivot on a[row][col]
    private void pivot(int row, int col) {
        for (int i = row + 1; i < m; i++) {
            double alpha = a[i][col] / a[row][col];
            a[i][col] = 0.0;
            for (int j = col + 1; j <= n; j++) {
                a[i][j] -= alpha * a[row][j];
            }
        }
    }

    /**
     * Returns true if there exists a solution to the linear system of
     * equations <em>Ax</em> = <em>b</em>.
     *
     * @return {@code true} if there exists a solution to the linear system
     *         of equations <em>Ax</em> = <em>b</em>; {@code false} otherwise
     */
    public boolean isFeasible() {
        // A row below the pivots represents 0 = a[row][n], to tolerance.
        for (int row = rank; row < m; row++) {
            if (Math.abs(a[row][n]) > EPSILON) return false;
        }
        return true;
    }


    /**
     * Returns a solution to the linear system of equations <em>Ax</em> = <em>b</em>.
     *
     * @return a solution <em>x</em> to the linear system of equations
     *         <em>Ax</em> = <em>b</em>; {@code null} if no such solution
     */
    public double[] primal() {
        if (!isFeasible()) return null;

        // back substitution
        double[] x = new double[n];  // free variables stay zero
        for (int row = rank - 1; row >= 0; row--) {
            int col = pivotColumn[row];
            assert Math.abs(a[row][col]) > EPSILON;

            double sum = 0.0;
            for (int j = col + 1; j < n; j++) {
                sum += a[row][j] * x[j];
            }
            x[col] = (a[row][n] - sum) / a[row][col];
        }
        return x;
    }


    // check that Ax = b
    private boolean certifySolution(double[][] A, double[] b) {
        double[] x = primal();
        if (x == null) return true;  // this solver certifies returned solutions

        for (int i = 0; i < m; i++) {
            double sum = 0.0;
            for (int j = 0; j < n; j++) {
                sum += A[i][j] * x[j];
            }
            if (Math.abs(sum - b[i]) > EPSILON) {
                StdOut.println("not feasible");
                StdOut.println("b[" + i + "] = " + b[i] + ", sum = " + sum);
                return false;
            }
        }
        return true;
    }


    /**
     * Unit tests the {@code GaussianElimination} data type.
     */
    private static void test(String name, double[][] A, double[] b) {
        StdOut.println("----------------------------------------------------");
        StdOut.println(name);
        StdOut.println("----------------------------------------------------");
        GaussianElimination gaussian = new GaussianElimination(A, b);
        double[] x = gaussian.primal();
        if (gaussian.isFeasible()) {
            for (int i = 0; i < x.length; i++) {
                StdOut.printf("%.6f\n", x[i]);
            }
        }
        else {
            StdOut.println("System is infeasible");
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
        test("test 1 (3-by-3 system, nonsingular)", A, b);
    }

    // 3-by-3 nonsingular system
    private static void test2() {
        double[][] A = {
            {  1, -3,   1 },
            {  2, -8,   8 },
            { -6,  3, -15 }
        };
        double[] b = { 4, -2, 9 };
        test("test 2 (3-by-3 system, nonsingular)", A, b);
    }

    // 5-by-5 singular: no solutions
    private static void test3() {
        double[][] A = {
            {  2, -3, -1,  2,  3 },
            {  4, -4, -1,  4, 11 },
            {  2, -5, -2,  2, -1 },
            {  0,  2,  1,  0,  4 },
            { -4,  6,  0,  0,  7 },
        };
        double[] b = { 4, 4, 9, -6, 5 };
        test("test 3 (5-by-5 system, no solutions)", A, b);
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
        test("test 4 (5-by-5 system, infinitely many solutions)", A, b);
    }

    // 3-by-3 singular: no solutions
    private static void test5() {
        double[][] A = {
            {  2, -1,  1 },
            {  3,  2, -4 },
            { -6,  3, -3 },
        };
        double[] b = { 1, 4, 2 };
        test("test 5 (3-by-3 system, no solutions)", A, b);
    }

    // 3-by-3 singular: infinitely many solutions
    private static void test6() {
        double[][] A = {
            {  1, -1,  2 },
            {  4,  4, -2 },
            { -2,  2, -4 },
        };
        double[] b = { -3, 1, 6 };
        test("test 6 (3-by-3 system, infinitely many solutions)", A, b);
    }

    // 4-by-3 full rank and feasible system
    private static void test7() {
        double[][] A = {
            { 0, 1,  1 },
            { 2, 4, -2 },
            { 0, 3, 15 },
            { 2, 8, 14 }
        };
        double[] b = { 4, 2, 36, 42 };
        test("test 7 (4-by-3 system, full rank)", A, b);
    }

    // 4-by-3 full rank and infeasible system
    private static void test8() {
        double[][] A = {
            { 0, 1,  1 },
            { 2, 4, -2 },
            { 0, 3, 15 },
            { 2, 8, 14 }
        };
        double[] b = { 4, 2, 36, 40 };
        test("test 8 (4-by-3 system, no solution)", A, b);
    }

    // 3-by-4 full rank system
    private static void test9() {
        double[][] A = {
            {  1, -3,   1,  1 },
            {  2, -8,   8,  2 },
            { -6,  3, -15,  3 }
        };
        double[] b = { 4, -2, 9 };
        test("test 9 (3-by-4 system, full rank)", A, b);
    }

    // The first column has no pivot; the second column fixes x[1] at 1.
    private static void test10() {
        double[][] A = {
            { 0, 1 },
            { 0, 0 }
        };
        double[] b = { 1, 0 };
        test("test 10 (2-by-2 system, no pivot in the first column)", A, b);
    }

    /**
     * Unit tests the {@code GaussianElimination} data type.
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
        test8();
        test9();
        test10();

        // m-by-n random system
        int m = Integer.parseInt(args[0]);
        int n = m;
        if (args.length > 1) n = Integer.parseInt(args[1]);

        double[][] A = new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                A[i][j] = StdRandom.uniformInt(1000);
        double[] b = new double[m];
        for (int i = 0; i < m; i++)
            b[i] = StdRandom.uniformInt(1000);

        test("random " + m + "-by-" + n + " system", A, b);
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
