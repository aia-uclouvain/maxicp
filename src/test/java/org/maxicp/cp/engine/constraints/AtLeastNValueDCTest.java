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

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.maxicp.search.Searches.staticOrderBinary;


public class AtLeastNValueDCTest extends CPSolverTest {

    @ParameterizedTest
    @MethodSource("getSolver")
    public void atLeastNValueTest1(CPSolver cp) {

        int n = 4;
        CPIntVar[] Xs = CPFactory.makeIntVarArray(cp, n, 0, 3);
        CPIntVar y = CPFactory.makeIntVar(cp, 2, 5);

        cp.post(CPFactory.eq(Xs[0],0));
        cp.post(CPFactory.eq(Xs[1],0));
        cp.post(CPFactory.eq(Xs[2],0));
        cp.post(new AtLeastNValueDC(Xs, y));

        assertFalse(Xs[3].contains(0));
        assertEquals(3, Xs[3].size());
        assertEquals(2, y.max());
    }


    @ParameterizedTest
    @MethodSource("getSolver")
    public void atLeastNValueTest2(CPSolver cp) {

        int n = 4;
        CPIntVar[] Xs = new CPIntVar[] {
                CPFactory.makeIntVar(cp, Set.of(-5,5)),
                CPFactory.makeIntVar(cp, Set.of(-5,5)),
                CPFactory.makeIntVar(cp, Set.of(-5,5)),
                CPFactory.makeIntVar(cp, Set.of(-9,-4,-5,0,4,6,10))
        };
        CPIntVar y = CPFactory.makeIntVar(cp, 3, 5);

        cp.post(new AtLeastNValueDC(Xs, y));

        assertFalse(Xs[3].contains(-5));
        assertEquals(6, Xs[3].size());
        assertEquals(3, y.max());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void atLeastNValueTest3(CPSolver cp) {

        // should collect the same number of solutions as the AtLeastNValueFWC but without fails

        int n = 4;
        CPIntVar[] Xs = new CPIntVar[] {
                CPFactory.makeIntVar(cp, Set.of(-1,4,5)),
                CPFactory.makeIntVar(cp, Set.of(-1,4,5)),
                CPFactory.makeIntVar(cp, Set.of(-1,4,5)),
                CPFactory.makeIntVar(cp, Set.of(-1,4,5))
        };
        CPIntVar y = CPFactory.makeIntVar(cp, 3, 5);

        DFSearch dfSearch = CPFactory.makeDfs(cp, Searches.staticOrderBinary(Xs));

        cp.getStateManager().saveState();

        cp.post(new AtLeastNValueDC(Xs, y));

        SearchStatistics stats1 = dfSearch.solve();
        int nSolutions1 = stats1.numberOfSolutions();

        cp.getStateManager().restoreState();

        cp.post(new AtLeastNValueFWC(Xs, y));

        SearchStatistics stats2 = dfSearch.solve();
        int nSolutions2 = stats2.numberOfSolutions();

        assertEquals(nSolutions1, nSolutions2);

        assertEquals(0, stats2.numberOfFailures());

    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testBestAssignmentHelpers(CPSolver cp) {
        CPIntVar[] xs = CPFactory.makeIntVarArray(cp, 3, 0, 2);
        CPIntVar y = CPFactory.makeIntVar(cp, 2, 3);
        AtLeastNValueDC c = new AtLeastNValueDC(xs, y);
        assertFalse(c.hasValInBestAssignment(0));
        cp.post(c);
        assertTrue(c.hasValInBestAssignment(0));
        assertTrue(xs[0].contains(c.getValInBestAssignment(0)));
        assertFalse(c.hasValInBestAssignment(-1));
        assertFalse(c.hasValInBestAssignment(5));
    }

}
