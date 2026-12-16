/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.examples.modeling.nqueens;


import org.maxicp.ModelDispatcher;
import org.maxicp.cp.modeling.ConcreteCPModel;
import org.maxicp.modeling.IntVar;
import org.maxicp.modeling.algebra.integer.IntExpression;
import org.maxicp.search.DFSearch;
import org.maxicp.search.SearchStatistics;
import org.maxicp.search.DFSTreeRecorder;

import java.util.Arrays;
import java.util.concurrent.ExecutionException;

import static org.maxicp.modeling.Factory.*;
import static org.maxicp.search.Searches.*;

/**
 * The N-Queens Problem with search-tree recording and TikZ export.
 *
 * <p>Place {@code n} queens on an {@code n x n} chessboard so that no two queens attack
 * each other (no two queens share the same row, column, or diagonal).
 * Demonstrates attaching a {@link DFSTreeRecorder} listener to a {@link DFSearch} and
 * exporting the explored search tree to LaTeX/TikZ.
 * See <a href="http://csplib.org/Problems/prob054/">CSPLib prob054</a>.
 */
public class NQueensSearchTree {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        int n = 7;

        ModelDispatcher model = makeModelDispatcher();

        IntVar[] q = model.intVarArray(n, n);
        IntExpression[] qL = model.intVarArray(n,i -> q[i].plus(i));
        IntExpression[] qR = model.intVarArray(n,i -> q[i].minus(i));

        model.add(allDifferent(q));
        model.add(allDifferent(qL));
        model.add(allDifferent(qR));

        ConcreteCPModel cp = model.cpInstantiate();
        DFSearch dfs = cp.dfSearch(staticOrderBinary(q));

        dfs.onSolution(() -> {
            System.out.println(Arrays.toString(q));
        });

        DFSTreeRecorder treeRecorder = new DFSTreeRecorder();
        dfs.setDFSListener(treeRecorder);

        SearchStatistics stats = dfs.solve();

        treeRecorder.toTikz(0.2,0.4,0.2, 1.5);

        System.out.println(stats);

    }
}