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
import org.maxicp.cp.engine.core.CPIntVar;
import org.maxicp.cp.engine.core.CPSolver;

import static org.junit.jupiter.api.Assertions.*;

public class MulCteResTest extends CPSolverTest {

    @ParameterizedTest
    @MethodSource("getSolver")
    public void test1(CPSolver cp) {
        CPIntVar x = CPFactory.makeIntVar(cp, 2, 5);
        CPIntVar y = CPFactory.makeIntVar(cp, 2, 5);
        cp.post(new MulCteRes(x, y, 4));
        assertEquals(2,x.max());
        assertEquals(2,y.max());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void test2(CPSolver cp) {
        CPIntVar x = CPFactory.makeIntVar(cp, -2, 2);
        CPIntVar y = CPFactory.makeIntVar(cp, -2, 2);
        cp.post(new MulCteRes(x, y, 0));
        cp.post(CPFactory.neq(x, 0));
        assertEquals(0,y.min());
        assertEquals(0,y.max());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void test3(CPSolver cp) {
        CPIntVar x = CPFactory.makeIntVar(cp, -2, 2);
        CPIntVar y = CPFactory.makeIntVar(cp, -2, 2);
        cp.post(new MulCteRes(y, x, 0));
        cp.post(CPFactory.neq(x, 0));
        assertEquals(0,y.min());
        assertEquals(0,y.max());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void test4(CPSolver cp) {
        CPIntVar x = CPFactory.makeIntVar(cp, -2, 5);
        CPIntVar y = CPFactory.makeIntVar(cp, 2, 5);
        cp.post(new MulCteRes(x, y, 0));
        assertEquals(0,x.min());
        assertEquals(0,x.max());
        assertEquals(2,y.min());
        assertEquals(5,y.max());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testSameVarDelegatesToSquare(CPSolver cp) {
        CPIntVar x = CPFactory.makeIntVar(cp, -5, 5);
        cp.post(new MulCteRes(x, x, 9));
        org.maxicp.search.DFSearch dfs = CPFactory.makeDfs(cp, org.maxicp.search.Searches.firstFailBinary(x));
        java.util.Set<Integer> sols = new java.util.HashSet<>();
        dfs.onSolution(() -> sols.add(x.min()));
        dfs.solve();
        assertEquals(java.util.Set.of(-3, 3), sols);
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testZeroResultInconsistentWhenNoZeroInDomains(CPSolver cp) {
        CPIntVar x = CPFactory.makeIntVar(cp, 1, 5);
        CPIntVar y = CPFactory.makeIntVar(cp, -5, -1);
        assertThrows(org.maxicp.util.exception.InconsistencyException.class, () ->
                cp.post(new MulCteRes(x, y, 0)));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testAllSolutionsMixedSignsPositiveAndNegativeC(CPSolver cp) {
        int[] constants = new int[]{-12, -6, 0, 6, 12};
        for (int c : constants) {
            cp.getStateManager().saveState();
            CPIntVar x = CPFactory.makeIntVar(cp, -6, 6);
            CPIntVar y = CPFactory.makeIntVar(cp, -6, 6);
            cp.post(new MulCteRes(x, y, c));
            int expected = 0;
            for (int xv = -6; xv <= 6; xv++) {
                for (int yv = -6; yv <= 6; yv++) {
                    if (xv * yv == c) expected++;
                }
            }
            org.maxicp.search.DFSearch dfs = CPFactory.makeDfs(cp, org.maxicp.search.Searches.firstFailBinary(x, y));
            dfs.onSolution(() -> assertEquals(c, x.min() * y.min()));
            org.maxicp.search.SearchStatistics stats = dfs.solve();
            assertEquals(expected, stats.numberOfSolutions(), "Wrong solution count for c=" + c);
            cp.getStateManager().restoreState();
        }
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testFixedFactorBranches(CPSolver cp) {
        cp.getStateManager().saveState();
        CPIntVar x = CPFactory.makeIntVar(cp, 3, 3);
        CPIntVar y = CPFactory.makeIntVar(cp, -10, 10);
        cp.post(new MulCteRes(x, y, -12));
        assertTrue(y.isFixed());
        assertEquals(-4, y.min());
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        CPIntVar x2 = CPFactory.makeIntVar(cp, -10, 10);
        CPIntVar y2 = CPFactory.makeIntVar(cp, -2, -2);
        cp.post(new MulCteRes(x2, y2, 10));
        assertTrue(x2.isFixed());
        assertEquals(-5, x2.min());
        cp.getStateManager().restoreState();
    }

}
