/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.examples.raw.magicsquare;


import org.maxicp.cp.CPFactory;
import org.maxicp.cp.engine.constraints.AllDifferentDC;
import org.maxicp.cp.engine.core.CPIntVar;
import org.maxicp.cp.engine.core.CPSolver;
import org.maxicp.search.SearchMethod;
import org.maxicp.search.SearchStatistics;

import java.util.Arrays;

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

        int n = 10;
        int sumResult = n * (n * n + 1) / 2;

        CPSolver cp = CPFactory.makeSolver();
        CPIntVar[][] x = new CPIntVar[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                x[i][j] = CPFactory.makeIntVar(cp, 1, n * n);
            }
        }


        CPIntVar[] xFlat = new CPIntVar[x.length * x.length];
        for (int i = 0; i < x.length; i++) {
            System.arraycopy(x[i], 0, xFlat, i * x.length, x.length);
        }


        // AllDifferent
        //cp.post(CPFactory.allDifferent(xFlat));
        cp.post(new AllDifferentDC(xFlat));

        // Sum on lines
        for (int i = 0; i < n; i++) {
            cp.post(CPFactory.sum(x[i], sumResult));
        }

        // Sum on columns
        for (int j = 0; j < x.length; j++) {
            CPIntVar[] column = new CPIntVar[n];
            for (int i = 0; i < x.length; i++)
                column[i] = x[i][j];
            cp.post(CPFactory.sum(column, sumResult));
        }

        // Sum on diagonals
        CPIntVar[] diagonalLeft = new CPIntVar[n];
        CPIntVar[] diagonalRight = new CPIntVar[n];
        for (int i = 0; i < x.length; i++) {
            diagonalLeft[i] = x[i][i];
            diagonalRight[i] = x[n - i - 1][i];
        }
        cp.post(CPFactory.sum(diagonalLeft, sumResult));
        cp.post(CPFactory.sum(diagonalRight, sumResult));

        SearchMethod search = CPFactory.makeBlackBox(cp);

        search.onSolution(() -> {
                    for (int i = 0; i < n; i++) {
                        System.out.println(Arrays.toString(x[i]));
                    }
                }
        );

        SearchStatistics stats = search.solve();

        System.out.println(stats);
    }

}
