/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.core;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.maxicp.cp.CPFactory;
import org.maxicp.cp.CPSolverTest;
import org.maxicp.modeling.algebra.VariableNotFixedException;
import org.maxicp.util.exception.InconsistencyException;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class CoreViewsAndVarsTest extends CPSolverTest {

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testCPFixedSetVar(CPSolver cp) {
        CPFixedSetVar s = new CPFixedSetVar(cp, new int[]{2, 5, 2, 7});
        assertEquals(3, s.size());
        assertEquals(3, s.nIncluded());
        assertEquals(0, s.nPossible());
        assertEquals(0, s.nExcluded());
        assertEquals(3, s.card().min());
        assertEquals(3, s.card().max());
        assertTrue(s.isFixed());
        assertTrue(s.isIncluded(2));
        assertTrue(s.isIncluded(5));
        assertTrue(s.isIncluded(7));
        assertFalse(s.isIncluded(3));
        assertFalse(s.isPossible(2));
        assertFalse(s.isPossible(3));
        assertTrue(s.isExcluded(3));
        assertFalse(s.isExcluded(2));
        assertSame(cp, s.getSolver());
        assertSame(cp.getModelProxy(), s.getModelProxy());

        int[] buf = new int[5];
        assertEquals(0, s.fillPossible(buf));
        assertEquals(0, s.fillExcluded(buf));
        assertEquals(3, s.fillIncluded(buf));
        assertEquals(Set.of(2, 5, 7), Set.of(buf[0], buf[1], buf[2]));

        // No-op mutators on fixed set
        s.include(3);
        s.exclude(2);
        s.includeAll();
        s.excludeAll();
        s.propagateOnDomainChange(new AbstractCPConstraint(cp) {});
        assertEquals(3, s.size());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testTriPartitionSetDomain(CPSolver cp) {
        TriPartitionSetDomain dom = new TriPartitionSetDomain(cp.getStateManager(), 4);
        AtomicInteger incCalls = new AtomicInteger();
        AtomicInteger excCalls = new AtomicInteger();
        AtomicInteger chgCalls = new AtomicInteger();
        SetDomainListener listener = new SetDomainListener() {
            @Override public void include() { incCalls.incrementAndGet(); }
            @Override public void exclude() { excCalls.incrementAndGet(); }
            @Override public void change() { chgCalls.incrementAndGet(); }
        };

        cp.getStateManager().saveState();
        dom.include(1, listener);
        assertEquals(1, incCalls.get());
        assertEquals(1, chgCalls.get());
        assertThrows(RuntimeException.class, () -> dom.exclude(1, listener));
        assertThrows(RuntimeException.class, () -> dom.include(1, listener));

        dom.exclude(2, listener);
        assertEquals(1, excCalls.get());
        assertEquals(2, chgCalls.get());
        assertThrows(RuntimeException.class, () -> dom.include(2, listener));
        // Excluding already-excluded element is a no-op
        dom.exclude(2, listener);
        assertEquals(1, excCalls.get());

        dom.includeAll(listener);
        assertEquals(2, incCalls.get());
        // Calling again when nPossible == 0 is a no-op
        dom.includeAll(listener);
        assertEquals(2, incCalls.get());
        assertEquals("", dom.toString());
        cp.getStateManager().restoreState();

        dom.excludeAll(listener);
        assertEquals(2, excCalls.get());
        dom.excludeAll(listener);
        assertEquals(2, excCalls.get());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testCPBoolVarIsEqual(CPSolver cp) {
        // Initially not containing value -> fixed false
        CPIntVar x0 = CPFactory.makeIntVar(cp, 1, 3);
        CPBoolVarIsEqual b0 = new CPBoolVarIsEqual(x0, 5);
        assertTrue(b0.isFalse());

        // Initially fixed to value -> fixed true
        CPIntVar x1 = CPFactory.makeIntVar(cp, 2, 2);
        CPBoolVarIsEqual b1 = new CPBoolVarIsEqual(x1, 2);
        assertTrue(b1.isTrue());

        // Fixing b true fixes x to v
        cp.getStateManager().saveState();
        CPIntVar x = CPFactory.makeIntVar(cp, 1, 4);
        CPBoolVarIsEqual b = new CPBoolVarIsEqual(x, 3);
        assertFalse(b.isFixed());
        b.fix(true);
        cp.fixPoint();
        assertTrue(x.isFixed());
        assertEquals(3, x.min());
        cp.getStateManager().restoreState();

        // Fixing b false removes v from x
        cp.getStateManager().saveState();
        CPIntVar x2 = CPFactory.makeIntVar(cp, 1, 4);
        CPBoolVarIsEqual b2 = new CPBoolVarIsEqual(x2, 3);
        b2.fix(false);
        cp.fixPoint();
        assertFalse(x2.contains(3));
        cp.getStateManager().restoreState();

        // Removing v from x fixes b false
        cp.getStateManager().saveState();
        CPIntVar x3 = CPFactory.makeIntVar(cp, 1, 4);
        CPBoolVarIsEqual b3 = new CPBoolVarIsEqual(x3, 3);
        x3.remove(3);
        cp.fixPoint();
        assertTrue(b3.isFalse());
        cp.getStateManager().restoreState();

        // Fixing x to v fixes b true; fixing x to other value fixes b false
        cp.getStateManager().saveState();
        CPIntVar x4 = CPFactory.makeIntVar(cp, 1, 4);
        CPBoolVarIsEqual b4 = new CPBoolVarIsEqual(x4, 3);
        x4.fix(3);
        cp.fixPoint();
        assertTrue(b4.isTrue());
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        CPIntVar x5 = CPFactory.makeIntVar(cp, 1, 4);
        CPBoolVarIsEqual b5 = new CPBoolVarIsEqual(x5, 3);
        x5.fix(2);
        cp.fixPoint();
        assertTrue(b5.isFalse());
        cp.getStateManager().restoreState();
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testCPIntVarViewOppositeAndDelta(CPSolver cp) {
        CPIntVar x = CPFactory.makeIntVar(cp, -2, 4);
        CPIntVar neg = new CPIntVarViewOpposite(x);
        assertEquals(-4, neg.min());
        assertEquals(2, neg.max());
        assertEquals(7, neg.size());
        assertTrue(neg.contains(-3));
        assertFalse(neg.contains(3));
        assertSame(cp, neg.getSolver());
        assertSame(cp.getModelProxy(), neg.getModelProxy());
        assertNotNull(neg.toString());

        int[] arr = new int[10];
        assertEquals(7, neg.fillArray(arr));

        List<Integer> deltaVals = new ArrayList<>();
        AtomicInteger boundChanges = new AtomicInteger();
        AtomicInteger domainChanges = new AtomicInteger();
        AtomicInteger fixedChanges = new AtomicInteger();
        neg.whenBoundChange(boundChanges::incrementAndGet);
        neg.whenDomainChange(domainChanges::incrementAndGet);
        neg.whenFixed(fixedChanges::incrementAndGet);
        neg.whenDomainChange(delta -> {
            int[] d = new int[10];
            int sz = delta.fillArray(d);
            for (int i = 0; i < sz; i++) deltaVals.add(d[i]);
        });

        neg.remove(-3); // removes 3 from x
        cp.fixPoint();
        assertTrue(deltaVals.contains(-3));
        assertTrue(domainChanges.get() >= 1);

        neg.removeBelow(-2); // x.removeAbove(2)
        cp.fixPoint();
        assertEquals(-2, neg.min());
        assertTrue(boundChanges.get() >= 1);

        neg.removeAbove(1); // x.removeBelow(-1)
        cp.fixPoint();
        assertEquals(1, neg.max());

        neg.fix(0);
        cp.fixPoint();
        assertTrue(neg.isFixed());
        assertEquals(0, neg.min());
        assertTrue(fixedChanges.get() >= 1);
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testCPIntVarViewMulAndDelta(CPSolver cp) {
        CPIntVar x = CPFactory.makeIntVar(cp, -2, 3);
        CPIntVar mul = CPFactory.mul(x, 2);
        List<Integer> deltaVals = new ArrayList<>();
        mul.whenDomainChange(delta -> {
            Iterator<Integer> it = delta.iterator();
            while (it.hasNext()) {
                deltaVals.add(it.next());
            }
        });
        mul.remove(4); // removes 2 from x
        cp.fixPoint();
        assertTrue(deltaVals.contains(4));
        assertFalse(x.contains(2));

        // Also test DeltaCPIntVarImpl ConcurrentModificationException on stale iterator
        CPIntVar y = CPFactory.makeIntVar(cp, 0, 5);
        DeltaCPIntVarImpl delta = new DeltaCPIntVarImpl(y);
        delta.update();
        y.remove(2);
        Iterator<Integer> stale = delta.iterator();
        assertSame(y, delta.variable());
        assertTrue(delta.changed());
        assertFalse(delta.minChanged());
        assertFalse(delta.maxChanged());
        assertEquals(1, delta.size());
        delta.update();
        assertThrows(ConcurrentModificationException.class, stale::hasNext);
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testCPIntervalVarOffsetAndStatusBoolVar(CPSolver cp) {
        CPIntervalVar base = CPFactory.makeIntervalVar(cp, true, 2, 4);
        base.setStartMin(1);
        base.setEndMax(10);
        CPIntervalVarOffset delayed = new CPIntervalVarOffset(base, 5);

        assertSame(cp, delayed.getSolver());
        assertSame(cp.getModelProxy(), delayed.getModelProxy());
        assertEquals(6, delayed.startMin());
        assertEquals(base.startMax() + 5, delayed.startMax());
        assertEquals(base.endMin() + 5, delayed.endMin());
        assertEquals(15, delayed.endMax());
        assertEquals(2, delayed.lengthMin());
        assertEquals(4, delayed.lengthMax());
        assertTrue(delayed.isOptional());
        assertFalse(delayed.isPresent());
        assertFalse(delayed.isAbsent());
        assertFalse(delayed.isFixed());
        assertEquals(base.slack(), delayed.slack());
        assertNotNull(delayed.toString());

        // Exercise status() CPBoolVar methods (fillArray, fillDeltaArray, remove, removeBelow/Above, toString)
        CPBoolVar status = delayed.status();
        assertNotNull(status.toString());
        int[] buf = new int[2];
        assertEquals(2, status.fillArray(buf));
        assertTrue(status.contains(0));
        assertTrue(status.contains(1));
        assertFalse(status.contains(2));
        List<Integer> statusDelta = new ArrayList<>();
        status.whenDomainChange(d -> {
            int[] arr = new int[2];
            int k = d.fillArray(arr);
            for (int i = 0; i < k; i++) statusDelta.add(arr[i]);
        });

        cp.getStateManager().saveState();
        delayed.setStartMin(7);
        delayed.setStartMax(9);
        delayed.setEndMin(10);
        delayed.setEndMax(13);
        delayed.setLengthMin(3);
        delayed.setLengthMax(3);
        delayed.setLength(3);
        delayed.setStart(8);
        delayed.setEnd(11);
        delayed.setPresent();
        cp.fixPoint();
        assertTrue(delayed.isPresent());
        assertTrue(delayed.isFixed());
        assertEquals("true", status.toString());
        assertTrue(statusDelta.contains(0));
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        delayed.setAbsent();
        cp.fixPoint();
        assertTrue(delayed.isAbsent());
        assertEquals("false", status.toString());
        cp.getStateManager().restoreState();

        // Exercise removeBelow / removeAbove / remove on status bool var
        cp.getStateManager().saveState();
        status.removeBelow(1);
        assertTrue(base.isPresent());
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        status.removeAbove(0);
        assertTrue(base.isAbsent());
        cp.getStateManager().restoreState();

        cp.getStateManager().saveState();
        status.remove(1);
        assertTrue(base.isAbsent());
        cp.getStateManager().restoreState();
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testCPIntVarDefaultMethodsAndMaximize(CPSolver cp) throws VariableNotFixedException {
        CPIntVar x = CPFactory.makeIntVar(cp, -3, 5);
        CPIntVar y = CPFactory.makeIntVar(cp, 1, 4);
        assertThrows(VariableNotFixedException.class, x::evaluate);

        assertEquals(x.min() + 2, x.plus(2).min());
        assertEquals(x.min() - 2, x.minus(2).min());
        assertEquals(x.min() + y.min(), x.plus(y).min());
        assertEquals(x.min() - y.max(), x.minus(y).min());
        assertEquals(0, x.abs().min());
        assertEquals(5, x.abs().max());

        // Test Maximize methods (setDelta, getVar, setBound, getBound, relax, setFilter, tighten unfixed)
        Maximize obj = new Maximize(x);
        assertSame(x, obj.getVar());
        assertThrows(IllegalArgumentException.class, () -> obj.setDelta(-1));
        assertThrows(RuntimeException.class, obj::tighten);
        obj.setDelta(2);
        obj.setBound(1);
        assertEquals(1, obj.getBound());
        obj.setFilter(false);
        obj.filter();
        assertEquals(-3, x.min()); // filter disabled
        obj.setFilter(true);
        obj.filter();
        assertEquals(1, x.min());
        x.fix(3);
        assertEquals(3, x.evaluate());
        obj.tighten();
        assertEquals(5, obj.getBound());
        obj.relax();
        assertEquals(Integer.MIN_VALUE, obj.getBound());
    }
}
