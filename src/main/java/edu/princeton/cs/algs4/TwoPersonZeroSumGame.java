/******************************************************************************
 *  Compilation:  javac TwoPersonZeroSumGame.java
 *  Execution:    java TwoPersonZeroSumGame m n
 *  Dependencies: LinearProgramming.java StdOut.java StdRandom.java
 *
 *  Solve an m-by-n two-person zero-sum game by reducing it to
 *  linear programming. For a strictly positive payoff matrix A:
 *
 *  (P)  max  1^T y          (D)  min  1^T x
 *       s.t. A y <= 1            s.t. A^T x >= 1
 *            y >= 0                   x >= 0
 *
 *  Normalize x to obtain the row strategy and y to obtain the column strategy.
 *
 ******************************************************************************/

package edu.princeton.cs.algs4;


/**
 *  The {@code TwoPersonZeroSumGame} class represents a data type for
 *  computing optimal row and column strategies to two-person zero-sum games.
 *  <p>
 *  The entry {@code payoff[i][j]} is the payoff to the row player
 *  when the row player chooses row {@code i} and the column player
 *  chooses column {@code j}. The row player maximizes this payoff
 *  and the column player minimizes it.
 *  <p>
 *  If the smallest entry is zero or negative, the constructor adds a
 *  constant to every entry to make the payoff matrix strictly positive.
 *  This shifts the value of the game by that constant and preserves the
 *  optimal strategies. For the resulting matrix <em>A</em>, the primal
 *  and dual linear programs are
 *  <blockquote><pre>
 *  (P)  max  1^T y          (D)  min  1^T x
 *       s.t. A y &le; 1            s.t. A^T x &ge; 1
 *            y &ge; 0                   x &ge; 0
 *  </pre></blockquote>
 *  Normalizing the dual solution <em>x</em> gives one probability per row.
 *  Normalizing the primal solution <em>y</em> gives one probability per column.
 *
 *  <p>
 *  Floating-point roundoff can affect the results.
 *  The pivot tolerance used by {@link LinearProgramming} can cause
 *  the solver to report that the linear program is unbounded
 *  or to return an incorrect solution, even when all arithmetic
 *  is exact.
 *  <p>
 *  For additional documentation, see
 *  <a href="https://algs4.cs.princeton.edu/65reductions">Section 6.5</a> of
 *  <i>Algorithms, 4th Edition</i> by Robert Sedgewick and Kevin Wayne.
 *
 *  @author Robert Sedgewick
 *  @author Kevin Wayne
 */
public class TwoPersonZeroSumGame {
    private static final double EPSILON = 1.0E-8;

    private final int m;            // number of rows
    private final int n;            // number of columns
    private LinearProgramming lp;   // linear program solver
    private double constant;        // constant added to each entry in payoff matrix
                                    // (0 if all entries are strictly positive)

    /**
     * Determines an optimal solution to the two-person zero-sum game
     * with the specified payoff matrix.
     *
     * @param  payoff the <em>m</em>-by-<em>n</em> payoff matrix
     * @throws IllegalArgumentException if {@code payoff} or any row is null,
     *         if the matrix has no rows or no columns, or if its rows have
     *         different lengths
     * @throws IllegalArgumentException if any payoff is NaN or infinite
     * @throws ArithmeticException if the solver reports that the linear
     *         program is unbounded
     */
    public TwoPersonZeroSumGame(double[][] payoff) {
        if (payoff == null || payoff.length == 0) {
            throw new IllegalArgumentException("payoff matrix must have at least one row");
        }
        if (payoff[0] == null || payoff[0].length == 0) {
            throw new IllegalArgumentException("payoff matrix must have at least one column");
        }
        m = payoff.length;
        n = payoff[0].length;
        for (int i = 1; i < m; i++) {
            if (payoff[i] == null || payoff[i].length != n) {
                throw new IllegalArgumentException("payoff matrix must be rectangular");
            }
        }

        double[] c = new double[n];
        double[] b = new double[m];
        double[][] A = new double[m][n];
        for (int i = 0; i < m; i++)
            b[i] = 1.0;
        for (int j = 0; j < n; j++)
            c[j] = 1.0;

        // find the smallest payoff
        constant = Double.POSITIVE_INFINITY;
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (!Double.isFinite(payoff[i][j])) {
                    throw new IllegalArgumentException("payoff must be finite");
                }
                if (payoff[i][j] < constant) constant = payoff[i][j];
            }
        }

        // add constant to every entry to make strictly positive
        if (constant <= 0) constant = -constant + 1;
        else               constant = 0;
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                A[i][j] = payoff[i][j] + constant;

        lp = new LinearProgramming(A, b, c);

        assert certifySolution(payoff);
    }

    /**
     * Returns the optimal value of this two-person zero-sum game.
     *
     * @return the optimal value of this two-person zero-sum game
     */
    public double value() {
        return 1.0 / scale() - constant;
    }

    // common optimal objective value of the primal and dual linear programs
    private double scale() {
        double[] y = lp.primal();
        double sum = 0.0;
        for (int j = 0; j < n; j++)
            sum += y[j];
        return sum;
    }

    /**
     * Returns an optimal mixed strategy for the row player.
     *
     * @return an array of length <em>m</em> whose entry <em>i</em>
     *         is the probability of choosing row <em>i</em>
     */
    public double[] row() {
        double scale = scale();
        double[] x = lp.dual();
        for (int i = 0; i < m; i++)
            x[i] /= scale;
        return x;
    }

    /**
     * Returns an optimal mixed strategy for the column player.
     *
     * @return an array of length <em>n</em> whose entry <em>j</em>
     *         is the probability of choosing column <em>j</em>
     */
    public double[] column() {
        double[] y = lp.primal();
        double tolerance = EPSILON * scale();

        // round tiny negative probabilities to zero before normalizing
        double sum = 0.0;
        for (int j = 0; j < n; j++) {
            if (y[j] < 0.0 && y[j] >= -tolerance) y[j] = 0.0;
            sum += y[j];
        }

        for (int j = 0; j < n; j++)
            y[j] /= sum;
        return y;
    }

/*
    public double[] column() {
        double scale = scale();
        double[] y = lp.primal();
        for (int j = 0; j < n; j++)
            y[j] /= scale;
        return y;
    }
*/

    /**************************************************************************
     *
     *  The code below is solely for testing correctness of the data type.
     *
     **************************************************************************/

    // is the normalized primal solution a probability distribution over columns?
    private boolean isPrimalFeasible() {
        double[] y = column();
        double sum = 0.0;
        for (int j = 0; j < n; j++) {
            if (y[j] < 0) {
                StdOut.println("column strategy not a probability distribution");
                StdOut.printf("    y[%d] = %f\n", j, y[j]);
                return false;
            }
            sum += y[j];
        }
        if (Math.abs(sum - 1.0) > EPSILON) {
            StdOut.println("column strategy y[] is not a probability distribution");
            StdOut.println("    sum = " + sum);
            return false;
        }
        return true;
    }

    // is the normalized dual solution a probability distribution over rows?
    private boolean isDualFeasible() {
        double[] x = row();
        double sum = 0.0;
        for (int i = 0; i < m; i++) {
            if (x[i] < 0) {
                StdOut.println("row strategy x[] is not a probability distribution");
                StdOut.printf("    x[%d] = %f\n", i, x[i]);
                return false;
            }
            sum += x[i];
        }
        if (Math.abs(sum - 1.0) > EPSILON) {
            StdOut.println("row strategy not a probability distribution");
            StdOut.println("    sum = " + sum);
            return false;
        }
        return true;
    }

    // is the solution a Nash equilibrium?
    private boolean isNashEquilibrium(double[][] payoff) {
        double[] x = row();
        double[] y = column();
        double value = value();

        // given y, find the row player's best pure response
        double opt1 = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < m; i++) {
            double sum = 0.0;
            for (int j = 0; j < n; j++) {
                sum += payoff[i][j] * y[j];
            }
            if (sum > opt1) opt1 = sum;
        }
        if (Math.abs(opt1 - value) > EPSILON) {
            StdOut.println("Optimal value = " + value);
            StdOut.println("Optimal best response for row player = " + opt1);
            return false;
        }

        // given x, find the column player's best pure response
        double opt2 = Double.POSITIVE_INFINITY;
        for (int j = 0; j < n; j++) {
            double sum = 0.0;
            for (int i = 0; i < m; i++) {
                sum += payoff[i][j] * x[i];
            }
            if (sum < opt2) opt2 = sum;
        }
        if (Math.abs(opt2 - value) > EPSILON) {
            StdOut.println("Optimal value = " + value);
            StdOut.println("Optimal best response for column player = " + opt2);
            return false;
        }

        return true;
    }

    private boolean certifySolution(double[][] payoff) {
        return isPrimalFeasible() && isDualFeasible() && isNashEquilibrium(payoff);
    }

    private static void test(String description, double[][] payoff) {
        StdOut.println();
        StdOut.println(description);
        StdOut.println("------------------------------------");
        TwoPersonZeroSumGame zerosum = new TwoPersonZeroSumGame(payoff);
        double[] x = zerosum.row();
        double[] y = zerosum.column();

        StdOut.print("x[] = [");
        for (int i = 0; i < x.length - 1; i++)
            StdOut.printf("%8.4f, ", x[i]);
        StdOut.printf("%8.4f]\n", x[x.length - 1]);

        StdOut.print("y[] = [");
        for (int j = 0; j < y.length - 1; j++)
            StdOut.printf("%8.4f, ", y[j]);
        StdOut.printf("%8.4f]\n", y[y.length - 1]);
        StdOut.println("value =  " + zerosum.value());
    }

    // row = { 4/7, 3/7 }, column = { 0, 4/7, 3/7 }, value = 20/7
    // http://en.wikipedia.org/wiki/Zero-sum
    private static void test1() {
        double[][] payoff = {
            { 30, -10,  20 },
            { 10,  20, -20 }
        };
        test("wikipedia", payoff);
    }

    // skew-symmetric => value = 0
    // Linear Programming by Chvatal, p. 230
    private static void test2() {
        double[][] payoff = {
            {  0,  2, -3,  0 },
            { -2,  0,  0,  3 },
            {  3,  0,  0, -4 },
            {  0, -3,  4,  0 }
        };
        test("Chvatal, p. 230", payoff);
    }

    // Linear Programming by Chvatal, p. 234
    // row    = { 0, 56/99, 40/99, 0, 0, 2/99, 0, 1/99 }
    // column = { 28/99, 30/99, 21/99, 20/99 }
    // value  = 4/99
    private static void test3() {
        double[][] payoff = {
            {  0,  2, -3,  0 },
            { -2,  0,  0,  3 },
            {  3,  0,  0, -4 },
            {  0, -3,  4,  0 },
            {  0,  0, -3,  3 },
            { -2,  2,  0,  0 },
            {  3, -3,  0,  0 },
            {  0,  0,  4, -4 }
        };
        test("Chvatal, p. 234", payoff);
    }

    // Linear Programming by Chvatal, p. 236
    // row    = { 0, 2/5, 7/15, 0, 2/15, 0, 0, 0 }
    // column = { 2/3, 0, 0, 1/3 }
    // value  = -1/3
    private static void test4() {
        double[][] payoff = {
            {  0,  2, -1, -1 },
            {  0,  1, -2, -1 },
            { -1, -1,  1,  1 },
            { -1,  0,  0,  1 },
            {  1, -2,  0, -3 },
            {  1, -1, -1, -3 },
            {  0, -3,  2, -1 },
            {  0, -2,  1, -1 },
        };
        test("Chvatal p. 236", payoff);
    }

    // rock, paper, scissors
    // row    = { 1/3, 1/3, 1/3 }
    // column = { 1/3, 1/3, 1/3 }
    private static void test5() {
        double[][] payoff = {
            {  0, -1,  1 },
            {  1,  0, -1 },
            { -1,  1,  0 }
        };
        test("rock, paper, scissors", payoff);
    }

    // value = 0, but could lead to negative probability
    // due to floating-point roundoff error
    private static void test6() {
        double[][] payoff = {
            { 0, 1, 0 },
            { 4, 0, 0 }
        };
        test("floating-point roundoff", payoff);
    }


    /**
     * Unit tests the {@code TwoPersonZeroSumGame} data type.
     *
     * @param args the number of rows and columns for the random game
     */
    public static void main(String[] args) {
        test1();
        test2();
        test3();
        test4();
        test5();
        test6();

        int m = Integer.parseInt(args[0]);
        int n = Integer.parseInt(args[1]);
        double[][] payoff = new double[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                payoff[i][j] = StdRandom.uniformDouble(-0.5, 0.5);
        test("random " + m + "-by-" + n, payoff);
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
