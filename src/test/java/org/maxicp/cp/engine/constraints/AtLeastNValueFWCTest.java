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
import org.maxicp.search.DFSearch;
import org.maxicp.search.SearchStatistics;
import org.maxicp.search.Searches;
import org.maxicp.util.exception.InconsistencyException;

import static org.junit.jupiter.api.Assertions.*;
import static org.maxicp.cp.CPFactory.*;
import static org.maxicp.search.Searches.firstFailBinary;

class AtLeastNValueFWCTest extends CPSolverTest {

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testAtLeast1(CPSolver cp) {
        int n = 4;
        CPIntVar[] Xs = CPFactory.makeIntVarArray(cp, n, 0, 3);
        CPIntVar y = CPFactory.makeIntVar(cp, 2, 2);
        cp.post(new AtLeastNValueFWC(Xs, y));

        DFSearch dfs = CPFactory.makeDfs(cp, Searches.firstFailBinary(Xs));


        dfs.onSolution(() -> {
            int[] values = new int[4];
            for (CPIntVar X : Xs) {
                values[X.min()] = 1;
            }
            assertTrue(values[0] + values[1] + values[2] + values[3] >= y.min());
        });

        SearchStatistics stats = dfs.solve();
        // 4^4 assignments minus the 4 using a single value
        assertEquals(252, stats.numberOfSolutions());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testMoreDistinctValuesThanNValueAllowed(CPSolver cp) {
        CPIntVar[] x = new CPIntVar[] {makeIntVar(cp, 1, 1), makeIntVar(cp, 0, 0)};
        CPIntVar y = makeIntVar(cp, 0, 2);
        cp.post(new AtLeastNValueFWC(x, y));
        // 2 distinct values satisfy #distinct >= y for every y in {0,1,2}
        assertEquals(0, y.min());
        assertEquals(3, y.size());
    }


    @ParameterizedTest
    @MethodSource("getSolver")
    public void testAtLeast2(CPSolver cp) {

        int n = 4;
        CPIntVar[] Xs = CPFactory.makeIntVarArray(cp, n, 0, 3);
        CPIntVar y = CPFactory.makeIntVar(cp, 2, 5);

        cp.post(CPFactory.eq(Xs[0],0));
        cp.post(CPFactory.eq(Xs[1],0));
        cp.post(CPFactory.eq(Xs[2],0));
        cp.post(new AtLeastNValueFWC(Xs, y));

        assertFalse(Xs[3].contains(0));
        assertEquals(3, Xs[3].size());
        assertEquals(2, y.max());


    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testAtLeast3(CPSolver cp) {

        int n = 4;
        CPIntVar[] Xs = CPFactory.makeIntVarArray(cp, n, 1, 4);
        CPIntVar y = CPFactory.makeIntVar(cp, 3, 4);

        cp.post(CPFactory.eq(Xs[0],1));
        cp.post(CPFactory.eq(Xs[1],1));
        cp.post(CPFactory.eq(Xs[2],2));
        cp.post(new AtLeastNValueFWC(Xs, y));


        assertEquals(2, Xs[3].size());
        assertEquals(3, y.max());
        assertEquals(3, y.min());
    }


    @ParameterizedTest
    @MethodSource("getSolver")
    public void testAtLeast4(CPSolver cp) {

        CPIntVar[] x = makeIntVarArray(cp, 5, 5);
        CPIntVar y = CPFactory.makeIntVar(cp, 5, 6);

        cp.post(new AtLeastNValueFWC(x, y));

        cp.post(eq(x[2], 3));
        try {
            cp.post(eq(x[1], 3));
            fail();
        } catch (InconsistencyException e) {

        }

    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testAtLeast5(CPSolver cp) {

        CPIntVar[] x = makeIntVarArray(cp, 5, 5);
        CPIntVar y = makeIntVar(cp, 5, 6);
        cp.post(new AtLeastNValueFWC(x, y));

        assertEquals(5, y.max());

        cp.post(eq(x[2], 3));
        try {
            cp.post(eq(x[1], 3));
            fail();
        } catch (InconsistencyException e) {

        }

    }

}