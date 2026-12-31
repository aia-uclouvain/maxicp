/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.setvar;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.maxicp.cp.CPFactory;
import org.maxicp.cp.CPSolverTest;
import org.maxicp.cp.engine.core.*;
import org.maxicp.search.DFSearch;
import org.maxicp.search.SearchStatistics;
import org.maxicp.util.exception.InconsistencyException;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.maxicp.cp.CPFactory.exclude;

public class SubsetTest extends CPSolverTest {

    @ParameterizedTest
    @MethodSource("getSolver")
    public void detectInconsistency(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPSetVar set2 = new CPSetVarImpl(cp, 10);

        set1.include(1);
        set2.exclude(1);

        assertThrows(InconsistencyException.class, () -> cp.post(new Subset(set1, set2)));

    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void staysActiveWhileSet2HasPossibleValues(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 3);
        CPSetVar set2 = new CPSetVarImpl(cp, 3);
        cp.post(new Subset(set1, set2));
        set2.include(2);
        set2.card().fix(2);
        cp.fixPoint();
        set1.include(0);
        cp.fixPoint();
        // set2 = {0, 2}, so 1 cannot be in set1
        assertTrue(set1.isExcluded(1));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void includeSet1(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPSetVar set2 = new CPSetVarImpl(cp, 10);

        set1.include(1);
        cp.post(new Subset(set1, set2));

        assertTrue(set2.isIncluded(1));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void ExcludeSet2(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPSetVar set2 = new CPSetVarImpl(cp, 10);

        set2.exclude(1);
        cp.post(new Subset(set1, set2));

        assertTrue(set1.isExcluded(1));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void detectInconsistencyCard(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPSetVar set2 = new CPSetVarImpl(cp, 10);

        set1.card().removeBelow(5);
        set2.card().removeAbove(4);

        assertThrows(InconsistencyException.class, () -> cp.post(new Subset(set1, set2)));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void deactivateOnFixSet1(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 3);
        CPSetVar set2 = new CPSetVarImpl(cp, 3);

        set1.includeAll();

        CPConstraint c = new Subset(set1, set2);

        cp.post(c);

        assertFalse(c.isActive());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void deactivateOnFixSet2(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 3);
        CPSetVar set2 = new CPSetVarImpl(cp, 3);

        set2.includeAll();

        CPConstraint c = new Subset(set1, set2);

        cp.post(c);

        assertFalse(c.isActive());
    }


    @ParameterizedTest
    @MethodSource("getSolver")
    public void test0(CPSolver cp) {
        int n = 3;
        CPSetVar set1 = new CPSetVarImpl(cp, n);
        CPSetVar set2 = new CPSetVarImpl(cp, n);

        cp.post(new Subset(set1, set2));

        Random r = new Random(0);
        DFSearch dfs = CPFactory.makeDfs(cp, CPSetVarTest.randomSetBranching(new CPSetVar[]{set1, set2}, r));
        SearchStatistics stats = dfs.solve();

        assertEquals(Math.pow(3, n), stats.numberOfSolutions());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testDifferentUniverseSizes(CPSolver cp) {
        // set1 has universe {0, 1, 2, 3}, set2 has universe {0, 1}:
        // elements 2 and 3 must be excluded from set1 immediately
        CPSetVar set1 = CPFactory.makeSetVar(cp, 4);
        CPSetVar set2 = CPFactory.makeSetVar(cp, 2);

        cp.post(CPFactory.subset(set1, set2));
        assertTrue(set1.isExcluded(2));
        assertTrue(set1.isExcluded(3));

        DFSearch dfs = CPFactory.makeDfs(cp, CPSetVarTest.randomSetBranching(new CPSetVar[]{set1, set2}, new Random(1)));
        dfs.onSolution(() -> {
            for (int v = 0; v < 4; v++) {
                if (set1.isIncluded(v)) {
                    assertTrue(set2.isIncluded(v));
                }
            }
        });
        SearchStatistics stats = dfs.solve();
        assertEquals(9, stats.numberOfSolutions()); // 3^2
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testSmallerFirstUniverse(CPSolver cp) {
        // set1 has universe {0, 1}, set2 has universe {0, 1, 2}
        CPSetVar set1 = CPFactory.makeSetVar(cp, 2);
        CPSetVar set2 = CPFactory.makeSetVar(cp, 3);

        cp.post(CPFactory.subset(set1, set2));

        DFSearch dfs = CPFactory.makeDfs(cp, CPSetVarTest.randomSetBranching(new CPSetVar[]{set1, set2}, new Random(2)));
        dfs.onSolution(() -> {
            for (int v = 0; v < 2; v++) {
                if (set1.isIncluded(v)) {
                    assertTrue(set2.isIncluded(v));
                }
            }
        });
        SearchStatistics stats = dfs.solve();
        assertEquals(9 * 2, stats.numberOfSolutions()); // 3^2 * 2 (element 2 free in set2)
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testOutOfUniverseIncludedInSet1Fails(CPSolver cp) {
        CPSetVar set1 = CPFactory.makeSetVar(cp, 4);
        CPSetVar set2 = CPFactory.makeSetVar(cp, 2);
        set1.include(3);
        assertThrows(InconsistencyException.class, () -> cp.post(CPFactory.subset(set1, set2)));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testAliasedSetDeactivatesImmediately(CPSolver cp) {
        CPSetVar set = CPFactory.makeSetVar(cp, 3);
        CPConstraint c = CPFactory.subset(set, set);
        cp.post(c);
        assertFalse(c.isActive());

        DFSearch dfs = CPFactory.makeDfs(cp, CPSetVarTest.randomSetBranching(new CPSetVar[]{set}, new Random(3)));
        assertEquals(8, dfs.solve().numberOfSolutions());
    }

}
