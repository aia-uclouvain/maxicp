/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.examples.modeling;


import org.maxicp.ModelDispatcher;
import org.maxicp.modeling.Factory;
import org.maxicp.modeling.IntVar;
import org.maxicp.modeling.algebra.integer.IntExpression;
import org.maxicp.modeling.constraints.AllDifferent;
import org.maxicp.search.SearchMethod;
import org.maxicp.search.SearchStatistics;
import org.maxicp.search.Searches;
import org.maxicp.util.TimeIt;

import java.util.Arrays;

import static org.maxicp.modeling.Factory.eq;
import static org.maxicp.modeling.Factory.sum;

/**
 * The Magic Square Problem.
 *
 * <p>Fill an {@code n x n} grid with distinct integers from {@code 1} to {@code n^2}
 * such that the sum of the numbers in every row, every column, and both main diagonals
 * equals the magic constant {@code n * (n^2 + 1) / 2}.
 * See <a href="http://csplib.org/Problems/prob019/">CSPLib prob019</a>.
 */
public class MagicSquare {

    //
    public static void main(String[] args) {


        int n = 5;
        int sumResult = n * (n * n + 1) / 2;

        ModelDispatcher model = Factory.makeModelDispatcher();

        IntVar[][] x = new IntVar[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                x[i][j] = model.intVar(1,n*n);
            }
        }

        IntVar[] xFlat = new IntVar[x.length * x.length];
        for (int i = 0; i < x.length; i++) {
            System.arraycopy(x[i], 0, xFlat, i * x.length, x.length);
        }

        // AllDifferent
        model.add(new AllDifferent(xFlat));

        // Sum on lines
        for (int i = 0; i < n; i++) {
            model.add(eq(sum(x[i]),sumResult));
        }

        // Sum on columns
        for (int j = 0; j < x.length; j++) {
            IntVar[] column = new IntVar[n];
            for (int i = 0; i < x.length; i++) {
                column[i] = x[i][j];
            }
            model.add(eq(sum(column),sumResult));
        }

        // Sum on diagonals
        IntVar[] diagonalLeft = new IntVar[n];
        IntVar[] diagonalRight = new IntVar[n];
        for (int i = 0; i < x.length; i++) {
            diagonalLeft[i] = x[i][i];
            diagonalRight[i] = x[n - i - 1][i];
        }
        model.add(eq(sum(diagonalLeft),sumResult));
        model.add(eq(sum(diagonalRight),sumResult));

        long time = TimeIt.run(() -> {
            model.runCP((cp) -> {
                SearchMethod search = cp.blackBoxSearch();
                search.onSolution(() -> {
                    for (int i = 0; i < n; i++) {
                        System.out.println(Arrays.toString(x[i]));
                    }
                });
                SearchStatistics stats = search.solve();
                System.out.println(stats);
            });
        });
        System.out.println(time);
    }

}
