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
import org.maxicp.search.Searches;
import org.maxicp.util.exception.InconsistencyException;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.maxicp.search.Searches.and;
import static org.maxicp.search.Searches.firstFailBinary;

public class IsSubsetTest extends CPSolverTest {

    @ParameterizedTest
    @MethodSource("getSolver")
    public void detectInconsistencyTrue(CPSolver cp) {
        CPBoolVar b = CPFactory.makeBoolVar(cp);
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPSetVar set2 = new CPSetVarImpl(cp, 10);

        set1.include(1);
        set2.exclude(1);
        b.fix(true);

        assertThrows(InconsistencyException.class, () -> cp.post(new IsSubset(b, set1, set2)));

    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void detectInconsistencyFalse(CPSolver cp) {
        CPBoolVar b = CPFactory.makeBoolVar(cp);
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPSetVar set2 = new CPSetVarImpl(cp, 10);

        set1.include(1);
        set1.excludeAll();
        set2.include(1);
        b.fix(false);

        assertThrows(InconsistencyException.class, () -> cp.post(new IsSubset(b, set1, set2)));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void detectSubSet(CPSolver cp) {
        CPBoolVar b = CPFactory.makeBoolVar(cp);
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPSetVar set2 = new CPSetVarImpl(cp, 10);

        set1.include(1);
        set1.include(2);
        set2.include(1);
        set2.include(2);
        set1.excludeAll();

        cp.post(new IsSubset(b, set1, set2));

        assertTrue(b.isTrue());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void detectNotSubSet(CPSolver cp) {
        CPBoolVar b = CPFactory.makeBoolVar(cp);
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPSetVar set2 = new CPSetVarImpl(cp, 10);

        set1.include(1);
        set1.include(2);
        set2.include(1);
        set2.exclude(2);

        cp.post(new IsSubset(b, set1, set2));

        assertTrue(b.isFalse());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void removeOnSubset(CPSolver cp) {
        CPBoolVar b = CPFactory.makeBoolVar(cp);
        CPSetVar set1 = new CPSetVarImpl(cp, 3);
        CPSetVar set2 = new CPSetVarImpl(cp, 3);

        b.fix(true);
        set1.include(1);
        set2.include(1);
        set2.exclude(2);

        cp.post(new IsSubset(b, set1, set2));

        assertTrue(set1.isExcluded(2));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void addOnNotSubset(CPSolver cp) {
        CPBoolVar b = CPFactory.makeBoolVar(cp);
        CPSetVar set1 = new CPSetVarImpl(cp, 3);
        CPSetVar set2 = new CPSetVarImpl(cp, 3);

        b.fix(false);
        set1.include(1);
        set2.include(1);
        set2.include(0);
        set2.exclude(2);

        cp.post(new IsSubset(b, set1, set2));

        assertTrue(set1.isIncluded(2));
    }



    @ParameterizedTest
    @MethodSource("getSolver")
    public void testCardinalityUpdate(CPSolver cp) {

        CPBoolVar b = CPFactory.makeBoolVar(cp);
        CPSetVar set1 = new CPSetVarImpl(cp, 3);
        CPSetVar set2 = new CPSetVarImpl(cp, 3);

        cp.post(new IsSubset(b, set1, set2));
        cp.post(CPFactory.eq(set1.card(),3));
        cp.post(CPFactory.eq(set2.card(),2));

        assertTrue(b.isFalse());
    }


    @ParameterizedTest
    @MethodSource("getSolver")
    public void detectInclusionWithPossible(CPSolver cp) {
        CPBoolVar b = CPFactory.makeBoolVar(cp);
        CPSetVar set1 = new CPSetVarImpl(cp, 3);
        CPSetVar set2 = new CPSetVarImpl(cp, 3);

        set1.include(0);
        set1.exclude(2);
        set2.include(0);
        set2.include(1);

        // set 1 = I{0} P{1} E{2}
        // set 2 = I{0,1} P{2}

        cp.post(new IsSubset(b, set1, set2));

        assertTrue(b.isTrue());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void test0(CPSolver cp) {
        int n = 3;
        CPBoolVar b = CPFactory.makeBoolVar(cp);
        CPSetVar set1 = new CPSetVarImpl(cp, n);
        CPSetVar set2 = new CPSetVarImpl(cp, n);

        cp.post(new IsSubset(b, set1, set2));

        Random r = new Random(42);
        DFSearch dfs = CPFactory.makeDfs(cp, and(Searches.firstFailBinary(b),CPSetVarTest.randomSetBranching(new CPSetVar[]{set1, set2}, r)));
        SearchStatistics stats = dfs.solve();

        assertEquals(Math.pow(4,n),stats.numberOfSolutions());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void test1(CPSolver cp) {
        int n = 3;
        CPBoolVar b = CPFactory.makeBoolVar(cp);
        CPSetVar set1 = new CPSetVarImpl(cp, n);
        CPSetVar set2 = new CPSetVarImpl(cp, n);

        cp.post(new IsSubset(b, set1, set2));

        Random r = new Random(42);
        DFSearch dfs = CPFactory.makeDfs(cp, and(CPSetVarTest.randomSetBranching(new CPSetVar[]{set1, set2}, r), Searches.firstFailBinary(b)));
        dfs.onSolution(() -> {
            if(b.isTrue()) {
                for(int i = 0; i < n; i++) {
                    if(set1.isIncluded(i)) {
                        assertTrue(set2.isIncluded(i));
                    }
                }
            } else {
                int includedExcluded = 0;
                for(int i = 0; i < n; i++) {
                    if(set1.isIncluded(i) && set2.isExcluded(i)) {
                        includedExcluded++;
                    }
                }
                assertTrue(includedExcluded > 0);
            }
        });
        SearchStatistics stats = dfs.solve();

        assertEquals(Math.pow(4,n),stats.numberOfSolutions());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testDeactivatesWhenEntailedTrueOrFalse(CPSolver cp) {
        // Case 1: upperBound(set1) <= lowerBound(set2) -> b = true and deactivated
        CPBoolVar b1 = CPFactory.makeBoolVar(cp);
        CPSetVar s1 = CPFactory.makeSetVar(cp, 3);
        CPSetVar s2 = CPFactory.makeSetVar(cp, 3);
        CPConstraint c1 = new IsSubset(b1, s1, s2);
        cp.post(c1);
        assertTrue(c1.isActive());
        s2.includeAll();
        cp.fixPoint();
        assertTrue(b1.isTrue());
        assertFalse(c1.isActive());

        // Case 2: card(set1).min > card(set2).max -> b = false and deactivated
        CPBoolVar b2 = CPFactory.makeBoolVar(cp);
        CPSetVar s3 = CPFactory.makeSetVar(cp, 3);
        CPSetVar s4 = CPFactory.makeSetVar(cp, 3);
        CPConstraint c2 = new IsSubset(b2, s3, s4);
        cp.post(c2);
        assertTrue(c2.isActive());
        cp.post(CPFactory.ge(s3.card(), 2));
        cp.post(CPFactory.le(s4.card(), 1));
        assertTrue(b2.isFalse());
        assertFalse(c2.isActive());

        // Case 3: set1 empty (card max == 0) -> b = true and deactivated
        CPBoolVar b3 = CPFactory.makeBoolVar(cp);
        CPSetVar s5 = CPFactory.makeSetVar(cp, 3);
        CPSetVar s6 = CPFactory.makeSetVar(cp, 3);
        CPConstraint c3 = new IsSubset(b3, s5, s6);
        cp.post(c3);
        cp.post(CPFactory.eq(s5.card(), 0));
        assertTrue(b3.isTrue());
        assertFalse(c3.isActive());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testAliasedSetFixesTrueAndDeactivates(CPSolver cp) {
        CPBoolVar b = CPFactory.makeBoolVar(cp);
        CPSetVar s = CPFactory.makeSetVar(cp, 3);
        CPConstraint c = new IsSubset(b, s, s);
        cp.post(c);
        assertTrue(b.isTrue());
        assertFalse(c.isActive());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testDifferentUniverseSizesAndFactory(CPSolver cp) {
        // set1 in {0, 1, 2}, set2 in {0, 1}: 8 * 4 = 32 solutions (9 with b=true, 23 with b=false)
        CPSetVar set1 = CPFactory.makeSetVar(cp, 3);
        CPSetVar set2 = CPFactory.makeSetVar(cp, 2);
        CPBoolVar b = CPFactory.isSubset(set1, set2);

        int[] trueCount = {0};
        int[] falseCount = {0};
        DFSearch dfs = CPFactory.makeDfs(cp,
                and(Searches.firstFailBinary(b), CPSetVarTest.randomSetBranching(new CPSetVar[]{set1, set2}, new Random(9))));
        dfs.onSolution(() -> {
            boolean isSub = true;
            for (int v = 0; v < 3; v++) {
                if (set1.isIncluded(v) && !set2.isIncluded(v)) {
                    isSub = false;
                }
            }
            assertEquals(isSub, b.isTrue());
            if (b.isTrue()) trueCount[0]++;
            else falseCount[0]++;
        });
        SearchStatistics stats = dfs.solve();
        assertEquals(32, stats.numberOfSolutions());
        assertEquals(9, trueCount[0]);
        assertEquals(23, falseCount[0]);
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testOutOfUniverseIncludedFixesFalse(CPSolver cp) {
        CPSetVar set1 = CPFactory.makeSetVar(cp, 3);
        CPSetVar set2 = CPFactory.makeSetVar(cp, 2);
        CPBoolVar b = CPFactory.isSubset(set1, set2);
        assertFalse(b.isFixed());
        set1.include(2);
        cp.fixPoint();
        assertTrue(b.isFalse());
    }

}
