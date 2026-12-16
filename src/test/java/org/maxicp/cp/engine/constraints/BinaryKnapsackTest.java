/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.maxicp.cp.CPFactory;
import org.maxicp.cp.CPSolverTest;
import org.maxicp.cp.engine.core.CPBoolVar;
import org.maxicp.cp.engine.core.CPIntVar;
import org.maxicp.cp.engine.core.CPSolver;
import org.maxicp.search.DFSearch;
import org.maxicp.search.SearchStatistics;
import org.maxicp.search.Searches;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.maxicp.search.Searches.branch;

class BinaryKnapsackTest extends CPSolverTest {

    @ParameterizedTest
    @MethodSource("getSolver")
    public void simpleTest(CPSolver cp) {
        CPBoolVar[] x = new CPBoolVar[3];
        for (int i = 0; i < 3; i++) {
            x[i] = CPFactory.makeBoolVar(cp);
        }
        int[] w = new int[]{1, 2, 4};
        CPIntVar load = CPFactory.makeIntVar(cp, 0, 3);
        cp.post(new BinaryKnapsack(x, w, load));

        assertFalse(x[0].isFixed());
        assertFalse(x[1].isFixed());
        assertTrue(x[2].isFalse());

        x[0].fix(true);
        x[1].fix(true);
        cp.fixPoint();
        assertEquals(3,load.min());
    }

    // decompose the constraint with a sum and view multiplication
    @ParameterizedTest
    @MethodSource("getSolver")
    public void randomTest(CPSolver cp) {
        int n = 10;
        Random r = new Random(0);
        for (int iter = 0; iter < 10; iter++) {
            CPBoolVar[] x = new CPBoolVar[n];
            int[] w = new int[n];
            CPIntVar[] loadExpr = new CPIntVar[n];
            for (int i = 0; i < n; i++) {
                x[i] = CPFactory.makeBoolVar(cp);
                w[i] = r.nextInt(10) + 1;
                loadExpr[i] = CPFactory.mul(x[i], w[i]);
            }
            CPIntVar load = CPFactory.makeIntVar(cp, 0, n);
            cp.getStateManager().saveState();
            cp.post(new BinaryKnapsack(x, w, load));
            DFSearch dfs = CPFactory.makeDfs(cp, Searches.firstFailBinary(x));
            long t0 = System.currentTimeMillis();
            SearchStatistics stat1 = dfs.solve();
            cp.getStateManager().restoreState();
            // using decomposition only
            cp.post(CPFactory.sum(loadExpr, load));
            long t1 = System.currentTimeMillis();
            SearchStatistics stat2 = dfs.solve();
            long t2 = System.currentTimeMillis();
            assertEquals(stat1.numberOfSolutions(), stat2.numberOfSolutions());
        }
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testNoSumPossibleInconsistencyAndBoundTightening(CPSolver cp) {
        // Weights all 8: sums are multiples of 8, so load=5 is impossible at root via noSumPossible
        CPBoolVar[] x = new CPBoolVar[4];
        for (int i = 0; i < 4; i++) x[i] = CPFactory.makeBoolVar(cp);
        int[] weights8 = new int[]{8, 8, 8, 8};

        cp.getStateManager().saveState();
        assertThrows(org.maxicp.util.exception.InconsistencyException.class, () ->
                cp.post(new BinaryKnapsack(x, weights8, 5)));
        cp.getStateManager().restoreState();

        // Load in [5, 11]: 5 is impossible (tightens min to 8), 11 is impossible (tightens max to 8)
        cp.getStateManager().saveState();
        CPIntVar load = CPFactory.makeIntVar(cp, 5, 11);
        cp.post(new BinaryKnapsack(x, weights8, load));
        assertEquals(8, load.min());
        assertEquals(8, load.max());
        cp.getStateManager().restoreState();

        // Test constructors with n parameter and int load
        int[] evenWeights = new int[]{2, 4, 6, 8};
        cp.getStateManager().saveState();
        CPIntVar load2 = CPFactory.makeIntVar(cp, 4, 10);
        cp.post(new BinaryKnapsack(x, evenWeights, load2, 4));
        DFSearch dfs1 = CPFactory.makeDfs(cp, Searches.firstFailBinary(x));
        SearchStatistics s1 = dfs1.solve();
        assertTrue(s1.numberOfSolutions() > 0);
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        cp.post(new BinaryKnapsack(x, evenWeights, 6, 4));
        DFSearch dfs2 = CPFactory.makeDfs(cp, Searches.firstFailBinary(x));
        SearchStatistics s2 = dfs2.solve();
        // Subsets summing to 6 from {2,4,6,8}: {2,4} and {6} => 2 solutions
        assertEquals(2, s2.numberOfSolutions());
        cp.getStateManager().restoreState();
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testForcedInclusionWhenSlackSmall(CPSolver cp) {
        CPBoolVar[] x = new CPBoolVar[4];
        for (int i = 0; i < 4; i++) x[i] = CPFactory.makeBoolVar(cp);
        int[] w = new int[]{10, 3, 2, 1};
        // Total sum = 16, min load = 12 => slack = 4 < 10 => item 0 (w=10) MUST be selected
        CPIntVar load = CPFactory.makeIntVar(cp, 12, 15);
        cp.post(new BinaryKnapsack(x, w, load));
        assertTrue(x[0].isTrue());
    }

}