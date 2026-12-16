/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.examples.raw.nqueens;

import org.maxicp.cp.CPFactory;
import org.maxicp.cp.engine.core.CPIntVar;
import org.maxicp.cp.engine.core.CPSolver;
import org.maxicp.search.DFSLinearizer;
import org.maxicp.search.DFSearch;
import org.maxicp.search.SearchStatistics;
import org.maxicp.search.Searches;

import static org.maxicp.cp.CPFactory.*;


/**
 * The N-Queens Problem with search-tree recording and replay.
 *
 * <p>Place {@code n} queens on an {@code n x n} chessboard so that no two queens attack
 * each other (no two queens share the same row, column, or diagonal).
 * Demonstrates recording a search execution with {@link DFSLinearizer} and replaying the
 * same branching decisions under stronger domain-consistent {@code AllDifferent} constraints
 * to compare propagation strength.
 * See <a href="http://csplib.org/Problems/prob054/">CSPLib prob054</a>.
 */
public class NQueensReplay {
    public static void main(String[] args) {
        int n = 13;

        CPSolver cp = CPFactory.makeSolver();
        CPIntVar[] q = CPFactory.makeIntVarArray(cp, n, n);
        CPIntVar[] qL = CPFactory.makeIntVarArray(n, i -> minus(q[i],i));
        CPIntVar[] qR = CPFactory.makeIntVarArray(n, i -> plus(q[i],i));

        cp.post(allDifferent(q));
        cp.post(allDifferent(qL));
        cp.post(allDifferent(qR));


        DFSLinearizer linearizer = new DFSLinearizer();

        DFSearch search = CPFactory.makeDfs(cp, Searches.firstFailBinary(q));

        SearchStatistics stats0 = search.solve();

        System.out.format("Original Statistics: %s\n", stats0);

        SearchStatistics stats1 = search.solve(linearizer);

        System.out.format("Statistics Replay: %s\n", stats1);

        SearchStatistics stats2 = search.replaySubjectTo(linearizer, q, () -> {
            cp.post(allDifferentDC(q));
            cp.post(allDifferentDC(qL));
            cp.post(allDifferentDC(qR));
        });
        System.out.println("Statistics Replay with DC AllDiff: " + stats2);



    }
}
