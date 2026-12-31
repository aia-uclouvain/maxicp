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
import org.maxicp.cp.engine.core.CPSetVar;
import org.maxicp.cp.engine.core.CPSetVarImpl;
import org.maxicp.cp.engine.core.CPSetVarTest;
import org.maxicp.cp.engine.core.CPSolver;
import org.maxicp.search.DFSearch;
import org.maxicp.search.SearchStatistics;
import org.maxicp.util.exception.InconsistencyException;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class NotSubsetTest extends CPSolverTest {

    @ParameterizedTest
    @MethodSource("getSolver")
    public void detectInconsistencyOnSubset(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPSetVar set2 = new CPSetVarImpl(cp, 10);

        set1.include(1);
        set1.excludeAll();
        set2.include(1);
        set2.include(2);

        assertThrows(InconsistencyException.class, () -> cp.post(new NotSubset(set1, set2)));

    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void addOnlyPossibleValue(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 3);
        CPSetVar set2 = new CPSetVarImpl(cp, 3);

        set1.exclude(1);
        set1.exclude(2);
        set2.exclude(0);

        cp.post(new NotSubset(set1, set2));

        assertTrue(set1.isIncluded(0));

    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void addOnlyPossibleValue2(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 3);
        CPSetVar set2 = new CPSetVarImpl(cp, 3);

        set1.include(0);
        set1.include(1);
        set2.include(0);
        set2.include(1);

        cp.post(new NotSubset(set1, set2));

        assertTrue(set1.isIncluded(2));
        assertTrue(set2.isExcluded(2));

    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void excludeOnlyPossibleValue(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 3);
        CPSetVar set2 = new CPSetVarImpl(cp, 3);

        set1.includeAll();
        set2.include(0);
        set2.include(1);

        cp.post(new NotSubset(set1, set2));

        assertTrue(set2.isExcluded(2));

    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void test0(CPSolver cp) {
        int n = 3;
        CPSetVar set1 = new CPSetVarImpl(cp, n);
        CPSetVar set2 = new CPSetVarImpl(cp, n);

        cp.post(new NotSubset(set1, set2));

        Random r = new Random(42);
        DFSearch dfs = CPFactory.makeDfs(cp, CPSetVarTest.randomSetBranching(new CPSetVar[]{set1, set2}, r));
        SearchStatistics stats = dfs.solve();

        assertEquals(Math.pow(4, n) - Math.pow(3, n), stats.numberOfSolutions());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testDeactivateOnCardinalityEntailment(CPSolver cp) {
        CPSetVar set1 = CPFactory.makeSetVar(cp, 4);
        CPSetVar set2 = CPFactory.makeSetVar(cp, 4);
        org.maxicp.cp.engine.core.CPConstraint c = CPFactory.notSubset(set1, set2);
        cp.post(c);
        assertTrue(c.isActive());
        assertEquals(1, set1.card().min()); // empty set cannot be a non-subset

        cp.post(CPFactory.ge(set1.card(), 3));
        cp.post(CPFactory.le(set2.card(), 2));
        assertFalse(c.isActive());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testDeactivateOnWitnessIncludedInSet1ExcludedInSet2(CPSolver cp) {
        CPSetVar set1 = CPFactory.makeSetVar(cp, 4);
        CPSetVar set2 = CPFactory.makeSetVar(cp, 4);
        org.maxicp.cp.engine.core.CPConstraint c = CPFactory.notSubset(set1, set2);
        cp.post(c);
        assertTrue(c.isActive());

        set1.include(2);
        set2.exclude(2);
        cp.fixPoint();
        assertFalse(c.isActive());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testEmptySet1FailsImmediately(CPSolver cp) {
        CPSetVar set1 = CPFactory.makeSetVar(cp, 3);
        CPSetVar set2 = CPFactory.makeSetVar(cp, 3);
        set1.card().fix(0);
        assertThrows(InconsistencyException.class, () -> cp.post(CPFactory.notSubset(set1, set2)));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testAliasedSetFailsImmediately(CPSolver cp) {
        CPSetVar set = CPFactory.makeSetVar(cp, 3);
        assertThrows(InconsistencyException.class, () -> cp.post(CPFactory.notSubset(set, set)));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testDifferentUniverseSizes(CPSolver cp) {
        // set1 in {0, 1, 2}, set2 in {0, 1}: total pairs = 8 * 4 = 32; subset pairs = 3^2 = 9 => 23 non-subset pairs
        CPSetVar set1 = CPFactory.makeSetVar(cp, 3);
        CPSetVar set2 = CPFactory.makeSetVar(cp, 2);
        cp.post(CPFactory.notSubset(set1, set2));

        DFSearch dfs = CPFactory.makeDfs(cp, CPSetVarTest.randomSetBranching(new CPSetVar[]{set1, set2}, new Random(7)));
        dfs.onSolution(() -> {
            boolean hasWitness = false;
            for (int v = 0; v < 3; v++) {
                if (set1.isIncluded(v) && !set2.isIncluded(v)) {
                    hasWitness = true;
                }
            }
            assertTrue(hasWitness);
        });
        assertEquals(32 - 9, dfs.solve().numberOfSolutions());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testOutOfUniverseWitnessDeactivates(CPSolver cp) {
        CPSetVar set1 = CPFactory.makeSetVar(cp, 3);
        CPSetVar set2 = CPFactory.makeSetVar(cp, 2);
        set1.include(2); // 2 is outside set2's universe => entailed
        org.maxicp.cp.engine.core.CPConstraint c = CPFactory.notSubset(set1, set2);
        cp.post(c);
        assertFalse(c.isActive());
    }
}
