/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.scheduling;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.maxicp.cp.CPFactory;
import org.maxicp.cp.CPSolverTest;
import org.maxicp.cp.engine.core.CPBoolVar;
import org.maxicp.cp.engine.core.CPIntVar;
import org.maxicp.cp.engine.core.CPIntervalVar;
import org.maxicp.cp.engine.core.CPSolver;
import org.maxicp.search.DFSearch;
import org.maxicp.search.SearchStatistics;
import org.maxicp.search.Searches;
import org.maxicp.util.exception.InconsistencyException;

import static org.junit.jupiter.api.Assertions.*;
import static org.maxicp.cp.CPFactory.*;

public class SchedulingAdditionalConstraintsTest extends CPSolverTest {

    @Test
    public void testSchedulingProfile() {
        Profile.Rectangle r1 = new Profile.Rectangle(1, 4, 2);
        Profile.Rectangle r2 = new Profile.Rectangle(2, 6, 3);
        assertEquals(1, r1.start());
        assertEquals(4, r1.end());
        assertEquals(3L, r1.dur());
        assertEquals(2, r1.height());
        assertTrue(r1.toString().contains("h:2"));

        Profile p = new Profile(r1, r2);
        assertEquals(p.size(), p.rectangles().length);
        assertEquals(0, p.get(p.rectangleIndex(0)).height());
        assertEquals(2, p.get(p.rectangleIndex(1)).height());
        assertEquals(5, p.get(p.rectangleIndex(2)).height());
        assertEquals(3, p.get(p.rectangleIndex(4)).height());
        assertEquals(0, p.get(p.rectangleIndex(6)).height());
        assertEquals(-1, p.rectangleIndex(Integer.MAX_VALUE));
        assertNotNull(p.toString());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testGeneralizedCumulativeChecker(CPSolver cp) {
        CPIntervalVar i1 = makeIntervalVar(cp, false, 2);
        CPIntervalVar i2 = makeIntervalVar(cp, true, 2);
        i1.setStartMin(0);
        i1.setEndMax(4);
        i2.setStartMin(0);
        i2.setEndMax(4);
        CPIntVar h1 = makeIntVar(cp, 2, 2);
        CPIntVar h2 = makeIntVar(cp, 1, 2);
        Activity[] acts = new Activity[]{new Activity(i1, h1), new Activity(i2, h2)};

        assertThrows(IllegalArgumentException.class, () -> new GeneralizedCumulativeChecker(acts, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> new GeneralizedCumulativeChecker(acts, 5, 3));

        // Violates max capacity when both overlap with height 2 + 2 = 4 > 3
        cp.getStateManager().saveState();
        cp.post(new GeneralizedCumulativeChecker(acts, 3));
        i1.setStart(0);
        i2.setPresent();
        i2.setStart(1);
        assertThrows(InconsistencyException.class, () -> {
            h2.fix(2);
            cp.fixPoint();
        });
        cp.getStateManager().restoreState();

        // Violates min capacity when height = 1 < 2
        cp.getStateManager().saveState();
        cp.post(new GeneralizedCumulativeChecker(acts, 2, 3));
        i1.setStart(0);
        i2.setPresent();
        i2.setStart(2);
        assertThrows(InconsistencyException.class, () -> {
            h2.fix(1);
            cp.fixPoint();
        });
        cp.getStateManager().restoreState();

        // Valid when i2 is absent
        cp.getStateManager().saveState();
        cp.post(new GeneralizedCumulativeChecker(acts, 2, 3));
        i1.setStart(0);
        i2.setAbsent();
        cp.fixPoint();
        assertTrue(i1.isFixed());
        assertTrue(i2.isAbsent());
        cp.getStateManager().restoreState();
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testIsStartBeforeStartIsStartBeforeEndIsEndBeforeEnd(CPSolver cp) {
        // Test IsStartBeforeStart all solutions vs brute force
        cp.getStateManager().saveState();
        CPIntervalVar a = makeIntervalVar(cp, false, 2);
        CPIntervalVar b = makeIntervalVar(cp, false, 2);
        a.setStartMin(0); a.setStartMax(3);
        b.setStartMin(0); b.setStartMax(3);
        CPBoolVar before = makeBoolVar(cp);
        cp.post(new IsStartBeforeStart(a, b, before));
        DFSearch dfs = CPFactory.makeDfs(cp, Searches.firstFailBinary(before, start(a), start(b)));
        dfs.onSolution(() -> assertEquals(a.startMin() <= b.startMin(), before.isTrue()));
        SearchStatistics stats = dfs.solve();
        assertEquals(16, stats.numberOfSolutions());
        cp.getStateManager().restoreState();

        // Test IsStartBeforeStart with deduced true / deduced false / absent
        cp.getStateManager().saveState();
        CPIntervalVar a2 = makeIntervalVar(cp, true, 2);
        CPIntervalVar b2 = makeIntervalVar(cp, true, 2);
        a2.setStartMin(0); a2.setStartMax(1);
        b2.setStartMin(2); b2.setStartMax(3);
        CPBoolVar bef2 = makeBoolVar(cp);
        cp.post(new IsStartBeforeStart(a2, b2, bef2));
        a2.setPresent(); b2.setPresent(); cp.fixPoint();
        assertTrue(bef2.isTrue());
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        CPIntervalVar a3 = makeIntervalVar(cp, true, 2);
        CPIntervalVar b3 = makeIntervalVar(cp, true, 2);
        a3.setStartMin(3); a3.setStartMax(4);
        b3.setStartMin(0); b3.setStartMax(1);
        CPBoolVar bef3 = makeBoolVar(cp);
        cp.post(new IsStartBeforeStart(a3, b3, bef3));
        a3.setPresent(); b3.setPresent(); cp.fixPoint();
        assertTrue(bef3.isFalse());
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        CPIntervalVar a4 = makeIntervalVar(cp, true, 2);
        CPIntervalVar b4 = makeIntervalVar(cp, true, 2);
        CPBoolVar bef4 = makeBoolVar(cp);
        cp.post(new IsStartBeforeStart(a4, b4, bef4));
        a4.setAbsent(); cp.fixPoint();
        assertFalse(bef4.isFixed());
        cp.getStateManager().restoreState();

        // Test IsStartBeforeEnd all solutions + deduced + absent
        cp.getStateManager().saveState();
        CPIntervalVar c = makeIntervalVar(cp, false, 2);
        CPIntervalVar d = makeIntervalVar(cp, false, 2);
        c.setStartMin(0); c.setStartMax(3);
        d.setStartMin(0); d.setStartMax(3);
        CPBoolVar sbe = makeBoolVar(cp);
        cp.post(new IsStartBeforeEnd(c, d, sbe));
        DFSearch dfs2 = CPFactory.makeDfs(cp, Searches.firstFailBinary(sbe, start(c), start(d)));
        dfs2.onSolution(() -> assertEquals(c.startMin() <= d.endMin(), sbe.isTrue()));
        assertEquals(16, dfs2.solve().numberOfSolutions());
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        CPIntervalVar c2 = makeIntervalVar(cp, true, 2);
        CPIntervalVar d2 = makeIntervalVar(cp, true, 2);
        c2.setStartMin(5); c2.setStartMax(6);
        d2.setStartMin(0); d2.setStartMax(1);
        CPBoolVar sbe2 = makeBoolVar(cp);
        cp.post(new IsStartBeforeEnd(c2, d2, sbe2));
        c2.setPresent(); d2.setPresent(); cp.fixPoint();
        assertTrue(sbe2.isFalse());
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        CPIntervalVar c3 = makeIntervalVar(cp, true, 2);
        CPIntervalVar d3 = makeIntervalVar(cp, true, 2);
        CPBoolVar sbe3 = makeBoolVar(cp);
        cp.post(new IsStartBeforeEnd(c3, d3, sbe3));
        d3.setAbsent(); cp.fixPoint();
        assertFalse(sbe3.isFixed());
        cp.getStateManager().restoreState();

        // Test IsEndBeforeEnd all solutions + deduced + absent
        cp.getStateManager().saveState();
        CPIntervalVar e = makeIntervalVar(cp, false, 2);
        CPIntervalVar f = makeIntervalVar(cp, false, 2);
        e.setStartMin(0); e.setStartMax(3);
        f.setStartMin(0); f.setStartMax(3);
        CPBoolVar ebe = makeBoolVar(cp);
        cp.post(new IsEndBeforeEnd(e, f, ebe));
        DFSearch dfs3 = CPFactory.makeDfs(cp, Searches.firstFailBinary(ebe, start(e), start(f)));
        dfs3.onSolution(() -> assertEquals(e.endMin() <= f.endMin(), ebe.isTrue()));
        assertEquals(16, dfs3.solve().numberOfSolutions());
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        CPIntervalVar e2 = makeIntervalVar(cp, true, 2);
        CPIntervalVar f2 = makeIntervalVar(cp, true, 2);
        e2.setStartMin(5); e2.setStartMax(6);
        f2.setStartMin(0); f2.setStartMax(1);
        CPBoolVar ebe2 = makeBoolVar(cp);
        cp.post(new IsEndBeforeEnd(e2, f2, ebe2));
        e2.setPresent(); f2.setPresent(); cp.fixPoint();
        assertTrue(ebe2.isFalse());
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        CPIntervalVar e3 = makeIntervalVar(cp, true, 2);
        CPIntervalVar f3 = makeIntervalVar(cp, true, 2);
        CPBoolVar ebe3 = makeBoolVar(cp);
        cp.post(new IsEndBeforeEnd(e3, f3, ebe3));
        e3.setAbsent(); cp.fixPoint();
        assertFalse(ebe3.isFixed());
        cp.getStateManager().restoreState();
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testIntervalVarLengthOrValue(CPSolver cp) {
        // Case 1: absent forces length == value
        cp.getStateManager().saveState();
        CPIntervalVar iv = makeIntervalVar(cp, true, 2, 5);
        iv.setStartMin(0); iv.setEndMax(10);
        CPIntVar len = makeIntVar(cp, 0, 6);
        cp.post(new IntervalVarLengthOrValue(iv, len, 0));
        iv.setAbsent();
        cp.fixPoint();
        assertTrue(len.isFixed());
        assertEquals(0, len.min());
        cp.getStateManager().restoreState();

        // Case 2: removing fallback value forces present and tightens bounds
        cp.getStateManager().saveState();
        CPIntervalVar iv2 = makeIntervalVar(cp, true, 2, 5);
        iv2.setStartMin(0); iv2.setEndMax(10);
        CPIntVar len2 = makeIntVar(cp, 0, 6);
        cp.post(new IntervalVarLengthOrValue(iv2, len2, 0));
        len2.remove(0);
        cp.fixPoint();
        assertTrue(iv2.isPresent());
        assertEquals(2, len2.min());
        assertEquals(5, len2.max());
        cp.getStateManager().restoreState();

        // Case 3: optional tightening when length.max != value and length.min != value
        cp.getStateManager().saveState();
        CPIntervalVar iv3 = makeIntervalVar(cp, true, 2, 6);
        iv3.setStartMin(0); iv3.setEndMax(10);
        CPIntVar len3 = makeIntVar(cp, 0, 4);
        cp.post(new IntervalVarLengthOrValue(iv3, len3, 0));
        assertEquals(4, iv3.lengthMax());
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        CPIntervalVar iv4 = makeIntervalVar(cp, true, 2, 6);
        iv4.setStartMin(0); iv4.setEndMax(10);
        CPIntVar len4 = makeIntVar(cp, 3, 10);
        cp.post(new IntervalVarLengthOrValue(iv4, len4, 10));
        assertEquals(3, iv4.lengthMin());
        cp.getStateManager().restoreState();
    }

    @Test
    public void testThetaLambdaTreeInsertLambdaAndOperations() {
        ThetaLambdaTree tree = new ThetaLambdaTree(4);
        tree.insertTheta(0, 0, 3);
        tree.insertTheta(1, 2, 4);
        assertEquals(7, tree.getThetaEct());
        assertEquals(7, tree.getThetaLambdaEct());

        tree.insertLambda(2, 10, 5);
        assertEquals(7, tree.getThetaEct());
        assertEquals(12, tree.getThetaLambdaEct());
        assertEquals(2, tree.getResponsibleForThetaLambdaEct());

        tree.insertLambda(3, 6, 6);
        assertEquals(13, tree.getThetaLambdaEct());
        assertEquals(3, tree.getResponsibleForThetaLambdaEct());

        tree.remove(3);
        assertEquals(12, tree.getThetaLambdaEct());
        assertEquals(2, tree.getResponsibleForThetaLambdaEct());

        tree.moveFromThetaToLambda(1);
        assertEquals(3, tree.getThetaEct());

        tree.reset();
        assertEquals(Integer.MIN_VALUE, tree.getThetaEct());
    }
}
