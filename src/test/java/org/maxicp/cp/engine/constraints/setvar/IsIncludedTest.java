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
import org.maxicp.util.exception.InconsistencyException;

import static org.junit.jupiter.api.Assertions.*;
import static org.maxicp.search.Searches.firstFailBinary;

public class IsIncludedTest extends CPSolverTest {


    @ParameterizedTest
    @MethodSource("getSolver")
    public void testInconsistencyTrue(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPBoolVar b = CPFactory.makeBoolVar(cp);

        set1.exclude(1);
        b.fix(true);

        assertThrows(InconsistencyException.class, () -> cp.post(new IsIncluded(b, set1,1)));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testInconsistencyFalse(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPBoolVar b = CPFactory.makeBoolVar(cp);

        set1.include(1);
        b.fix(false);

        assertThrows(InconsistencyException.class, () -> cp.post(new IsIncluded(b, set1,1)));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testIncludeOnTrue(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPBoolVar b = CPFactory.makeBoolVar(cp);

        b.fix(true);

        cp.post(new IsIncluded(b,set1, 1));

        assertTrue(set1.isIncluded(1));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testExcludeOnFalse(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPBoolVar b = CPFactory.makeBoolVar(cp);

        b.fix(false);

        cp.post(new IsIncluded(b, set1,1));

        assertTrue(set1.isExcluded(1));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testFalseOnExclude(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPBoolVar b = CPFactory.makeBoolVar(cp);

        set1.exclude(1);

        cp.post(new IsIncluded(b, set1,1));

        assertTrue(b.isFalse());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testTrueOnInclude(CPSolver cp) {
        CPSetVar set1 = new CPSetVarImpl(cp, 10);
        CPBoolVar b = CPFactory.makeBoolVar(cp);

        set1.include(1);

        cp.post(new IsIncluded(b, set1,1));

        assertTrue(b.isTrue());
    }

}
