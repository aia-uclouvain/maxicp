/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.algebra;

import org.junit.jupiter.api.Test;
import org.maxicp.ModelDispatcher;
import org.maxicp.modeling.BoolVar;
import org.maxicp.modeling.Factory;
import org.maxicp.modeling.IntVar;
import org.maxicp.modeling.IntervalVar;
import org.maxicp.modeling.SeqVar;
import org.maxicp.modeling.algebra.bool.*;
import org.maxicp.modeling.algebra.integer.*;
import org.maxicp.modeling.algebra.scheduling.*;
import org.maxicp.modeling.concrete.ConcreteModel;
import org.maxicp.modeling.concrete.ConcreteModelProxy;
import org.maxicp.modeling.symbolic.SymbolicModel;

import java.util.Set;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

public class AlgebraExpressionsTest {

    @Test
    public void testIntegerAlgebraExpressions() throws Exception {
        try (ModelDispatcher md = Factory.makeModelDispatcher()) {
            IntVar x = md.intVar(-3, 4);
            IntVar y = md.intVar(1, 3);
            IntVar fixedX = md.intVar(-2, -2);
            IntVar fixedY = md.intVar(3, 3);

            // Abs
            Abs abs = new Abs(x);
            assertEquals(0, abs.defaultMin());
            assertEquals(4, abs.defaultMax());
            assertTrue(abs.defaultContains(3));
            assertFalse(abs.defaultContains(-1));
            int[] buf = new int[10];
            assertEquals(5, abs.defaultFillArray(buf));
            assertEquals(8, abs.defaultSize());
            assertThrows(VariableNotFixedException.class, abs::defaultEvaluate);
            assertEquals(2, new Abs(fixedX).defaultEvaluate());
            assertEquals(abs, abs.mapSubexpressions(Function.identity()));
            assertNotNull(abs.toString());

            // CstMul
            CstMul cmNeg = new CstMul(x, -2);
            assertEquals(-8, cmNeg.defaultMin());
            assertEquals(6, cmNeg.defaultMax());
            assertTrue(cmNeg.defaultContains(-4));
            assertFalse(cmNeg.defaultContains(3));
            assertEquals(8, cmNeg.defaultFillArray(buf));
            assertEquals(4, new CstMul(fixedX, -2).defaultEvaluate());
            assertEquals(cmNeg, cmNeg.mapSubexpressions(Function.identity()));
            assertNotNull(cmNeg.toString());

            CstMul cmZero = new CstMul(x, 0);
            assertEquals(0, cmZero.defaultMin());
            assertEquals(0, cmZero.defaultMax());
            assertTrue(cmZero.defaultContains(0));
            assertFalse(cmZero.defaultContains(1));
            assertEquals(1, cmZero.defaultFillArray(buf));
            assertEquals(0, buf[0]);

            // CstOffset & UnaryMinus
            CstOffset co = new CstOffset(x, 5);
            assertEquals(2, co.defaultMin());
            assertEquals(9, co.defaultMax());
            assertTrue(co.defaultContains(5));
            assertEquals(8, co.defaultFillArray(buf));
            assertEquals(3, new CstOffset(fixedX, 5).defaultEvaluate());
            assertEquals(co, co.mapSubexpressions(Function.identity()));
            assertNotNull(co.toString());

            UnaryMinus um = new UnaryMinus(x);
            assertEquals(-4, um.defaultMin());
            assertEquals(3, um.defaultMax());
            assertTrue(um.defaultContains(2));
            assertEquals(8, um.defaultFillArray(buf));
            assertEquals(2, new UnaryMinus(fixedX).defaultEvaluate());
            assertEquals(um, um.mapSubexpressions(Function.identity()));
            assertNotNull(um.toString());

            // Sum & WeightedSum
            Sum sum = new Sum(new IntExpression[]{x, y});
            assertEquals(-2, sum.defaultMin());
            assertEquals(7, sum.defaultMax());
            assertEquals(1, new Sum(new IntExpression[]{fixedX, fixedY}).defaultEvaluate());
            assertThrows(VariableNotFixedException.class, sum::defaultEvaluate);
            assertNotNull(sum.mapSubexpressions(Function.identity()));
            assertNotNull(sum.toString());

            assertThrows(IllegalArgumentException.class, () -> new WeightedSum(new IntExpression[0], new int[0]));
            assertThrows(IllegalArgumentException.class, () -> new WeightedSum(new IntExpression[]{x}, new int[]{1, 2}));
            WeightedSum ws = new WeightedSum(new IntExpression[]{x, y}, new int[]{2, -3});
            assertEquals(-15, ws.defaultMin());
            assertEquals(5, ws.defaultMax());
            assertEquals(-13, new WeightedSum(new IntExpression[]{fixedX, fixedY}, new int[]{2, -3}).defaultEvaluate());
            assertNotNull(ws.mapSubexpressions(Function.identity()));
            assertNotNull(ws.computeSubexpressions());
            assertNotNull(ws.toString());

            // Min & Max
            Min minExpr = new Min(new IntExpression[]{x, y});
            assertEquals(-3, minExpr.defaultMin());
            assertEquals(3, minExpr.defaultMax());
            assertEquals(-2, new Min(new IntExpression[]{fixedX, fixedY}).defaultEvaluate());
            assertThrows(VariableNotFixedException.class, minExpr::defaultEvaluate);
            assertNotNull(minExpr.mapSubexpressions(Function.identity()));
            assertNotNull(minExpr.toString());

            Max maxExpr = new Max(new IntExpression[]{x, y});
            assertEquals(1, maxExpr.defaultMin());
            assertEquals(4, maxExpr.defaultMax());
            assertEquals(3, new Max(new IntExpression[]{fixedX, fixedY}).defaultEvaluate());
            assertThrows(VariableNotFixedException.class, maxExpr::defaultEvaluate);
            assertNotNull(maxExpr.mapSubexpressions(Function.identity()));
            assertNotNull(maxExpr.toString());

            // Element1D
            int[] arr = new int[]{10, 20, 10, 30};
            IntVar idx = md.intVar(-1, 4); // includes out-of-bounds indices
            Element1D elem = new Element1D(arr, idx);
            assertEquals(10, elem.defaultMin());
            assertEquals(30, elem.defaultMax());
            assertTrue(elem.defaultContains(20));
            assertFalse(elem.defaultContains(99));
            assertEquals(3, elem.defaultSize());
            assertEquals(3, elem.defaultFillArray(buf));
            assertEquals(1, elem.decisionVariables().size());
            assertEquals(20, new Element1D(arr, md.constant(1)).defaultEvaluate());
            assertEquals(elem, elem.mapSubexpressions(Function.identity()));
            assertNotNull(elem.computeSubexpressions());
            assertNotNull(elem.toString());

            // IntervalStart / IntervalEnd / IntervalLength (7th arg is isPresent)
            IntervalVar optIv = md.intervalVar(0, 10, 0, 10, 2, 4, false);
            IntervalStart optStart = new IntervalStart(optIv);
            assertThrows(RuntimeException.class, optStart::defaultMin);
            assertThrows(RuntimeException.class, optStart::defaultMax);
            assertThrows(RuntimeException.class, optStart::defaultEvaluate);
            assertThrows(RuntimeException.class, () -> optStart.defaultContains(0));
            assertThrows(RuntimeException.class, () -> optStart.defaultFillArray(buf));

            IntervalVar presIv = md.intervalVar(2, 5, 4, 9, 2, 4, true);
            IntervalStart is = new IntervalStart(presIv);
            assertEquals(2, is.defaultMin());
            assertEquals(5, is.defaultMax());
            assertTrue(is.defaultContains(3));
            assertFalse(is.defaultContains(6));
            assertEquals(4, is.defaultFillArray(buf));
            assertThrows(VariableNotFixedException.class, is::defaultEvaluate);
            assertNotNull(is.toString());

            IntervalEnd ie = new IntervalEnd(presIv);
            assertEquals(4, ie.defaultMin());
            assertEquals(9, ie.defaultMax());
            assertTrue(ie.defaultContains(6));
            assertFalse(ie.defaultContains(10));
            assertEquals(6, ie.defaultFillArray(buf));
            assertThrows(VariableNotFixedException.class, ie::defaultEvaluate);
            assertNotNull(ie.toString());

            IntervalLength il = new IntervalLength(presIv);
            assertEquals(2, il.defaultMin());
            assertEquals(4, il.defaultMax());
            assertTrue(il.defaultContains(3));
            assertFalse(il.defaultContains(5));
            assertEquals(3, il.defaultFillArray(buf));
            assertThrows(VariableNotFixedException.class, il::defaultEvaluate);
            assertNotNull(il.toString());

            IntervalVar fixedIv = md.intervalVar(2, 2, 5, 5, 3, 3, true);
            assertEquals(2, new IntervalStart(fixedIv).defaultEvaluate());
            assertEquals(5, new IntervalEnd(fixedIv).defaultEvaluate());
            assertEquals(3, new IntervalLength(fixedIv).defaultEvaluate());
        }
    }

    @Test
    public void testBoolAlgebraExpressions() throws Exception {
        try (ModelDispatcher md = Factory.makeModelDispatcher()) {
            BoolVar bUnfixed = md.boolVar();
            BoolVar bTrue = md.boolVar();
            BoolVar bFalse = md.boolVar();
            IntVar x = md.intVar(1, 4);
            IntVar y = md.intVar(5, 8);
            IntVar z = md.intVar(3, 6);

            // Or / And / Not / Eq / NotEq / LessOrEq / GreaterOrEq / InSet
            Eq eqTrue = new Eq(md.constant(3), md.constant(3));
            Eq eqFalse = new Eq(md.constant(3), md.constant(4));
            Eq eqDisjoint = new Eq(x, y);
            Eq eqOverlap = new Eq(x, z);
            assertTrue(eqTrue.isFixed());
            assertTrue(eqTrue.defaultEvaluateBool());
            assertTrue(eqFalse.isFixed());
            assertFalse(eqFalse.defaultEvaluateBool());
            assertFalse(eqDisjoint.isFixed());
            assertFalse(eqOverlap.isFixed());
            assertThrows(VariableNotFixedException.class, eqOverlap::defaultEvaluateBool);
            assertNotNull(eqOverlap.mapSubexpressions(Function.identity()));
            assertNotNull(eqOverlap.toString());

            NotEq neqDisjoint = new NotEq(x, y);
            assertTrue(neqDisjoint.isFixed());
            assertTrue(neqDisjoint.defaultEvaluateBool());
            assertFalse(new NotEq(md.constant(2), md.constant(2)).defaultEvaluateBool());
            assertThrows(VariableNotFixedException.class, () -> new NotEq(x, z).defaultEvaluateBool());
            assertNotNull(neqDisjoint.mapSubexpressions(Function.identity()));
            assertNotNull(neqDisjoint.toString());

            LessOrEq leTrue = new LessOrEq(x, y);
            LessOrEq leFalse = new LessOrEq(y, x);
            LessOrEq leUnfixed = new LessOrEq(x, z);
            assertTrue(leTrue.isFixed());
            assertTrue(leTrue.defaultEvaluateBool());
            assertTrue(leFalse.isFixed());
            assertFalse(leFalse.defaultEvaluateBool());
            assertFalse(leUnfixed.isFixed());
            assertThrows(VariableNotFixedException.class, leUnfixed::defaultEvaluateBool);
            assertNotNull(leUnfixed.mapSubexpressions(Function.identity()));
            assertNotNull(leUnfixed.toString());

            GreaterOrEq geTrue = new GreaterOrEq(y, x);
            GreaterOrEq geFalse = new GreaterOrEq(x, y);
            GreaterOrEq geUnfixed = new GreaterOrEq(x, z);
            assertTrue(geTrue.isFixed());
            assertTrue(geTrue.defaultEvaluateBool());
            assertTrue(geFalse.isFixed());
            assertFalse(geFalse.defaultEvaluateBool());
            assertFalse(geUnfixed.isFixed());
            assertThrows(VariableNotFixedException.class, geUnfixed::defaultEvaluateBool);
            assertNotNull(geUnfixed.mapSubexpressions(Function.identity()));
            assertNotNull(geUnfixed.toString());

            Or orTrue = new Or(new BoolExpression[]{bUnfixed, eqTrue});
            assertTrue(orTrue.isFixed());
            assertTrue(orTrue.defaultEvaluateBool());
            Or orFalse = new Or(new BoolExpression[]{eqFalse, leFalse});
            assertTrue(orFalse.isFixed());
            assertFalse(orFalse.defaultEvaluateBool());
            Or orUnfixed = new Or(new BoolExpression[]{bUnfixed, eqFalse});
            assertFalse(orUnfixed.isFixed());
            assertThrows(VariableNotFixedException.class, orUnfixed::defaultEvaluateBool);
            assertNotNull(orUnfixed.mapSubexpressions(Function.identity()));
            assertNotNull(orUnfixed.toString());

            And andFalse = new And(new BoolExpression[]{bUnfixed, eqFalse});
            assertTrue(andFalse.isFixed());
            assertFalse(andFalse.defaultEvaluateBool());
            And andTrue = new And(new BoolExpression[]{eqTrue, leTrue});
            assertTrue(andTrue.isFixed());
            assertTrue(andTrue.defaultEvaluateBool());
            And andUnfixed = new And(new BoolExpression[]{bUnfixed, eqTrue});
            assertFalse(andUnfixed.isFixed());
            assertThrows(VariableNotFixedException.class, andUnfixed::defaultEvaluateBool);
            assertNotNull(andUnfixed.mapSubexpressions(Function.identity()));
            assertNotNull(andUnfixed.toString());

            Not notTrue = new Not(eqFalse);
            assertTrue(notTrue.isFixed());
            assertTrue(notTrue.defaultEvaluateBool());
            assertFalse(new Not(eqTrue).defaultEvaluateBool());
            assertThrows(VariableNotFixedException.class, () -> new Not(bUnfixed).defaultEvaluateBool());
            assertNotNull(notTrue.mapSubexpressions(Function.identity()));
            assertNotNull(notTrue.toString());

            InSet inSet = new InSet(md.constant(2), Set.of(1, 2, 3));
            assertTrue(inSet.defaultEvaluateBool());
            assertFalse(new InSet(md.constant(5), Set.of(1, 2, 3)).defaultEvaluateBool());
            assertNotNull(inSet.mapSubexpressions(Function.identity()));
            assertNotNull(inSet.toString());

            // Scheduling boolean expressions: EndBeforeStart, StartBefore, StartAfter, EndBefore, EndAfter, Present
            IntervalVar early = md.intervalVar(0, 1, 2, 3, 2, 2, true);
            IntervalVar late = md.intervalVar(5, 6, 7, 8, 2, 2, true);
            IntervalVar mid = md.intervalVar(1, 6, 3, 8, 2, 2, true);
            IntervalVar opt = md.intervalVar(0, 5, 2, 7, 2, 2, false);

            EndBeforeStart ebsTrue = new EndBeforeStart(early, late);
            EndBeforeStart ebsFalse = new EndBeforeStart(late, early);
            EndBeforeStart ebsUnfixed = new EndBeforeStart(early, mid);
            assertTrue(ebsTrue.isFixed());
            assertTrue(ebsTrue.defaultEvaluateBool());
            assertTrue(ebsFalse.isFixed());
            assertFalse(ebsFalse.defaultEvaluateBool());
            assertFalse(ebsUnfixed.isFixed());
            assertThrows(VariableNotFixedException.class, ebsUnfixed::defaultEvaluateBool);
            assertNotNull(ebsTrue.computeSubexpressions());
            assertNotNull(ebsTrue.toString());

            StartBefore sbTrue = new StartBefore(early, md.constant(5));
            StartBefore sbFalse = new StartBefore(late, md.constant(2));
            StartBefore sbUnfixed = new StartBefore(mid, md.constant(3));
            assertTrue(sbTrue.isFixed() && sbTrue.defaultEvaluateBool());
            assertTrue(sbFalse.isFixed() && !sbFalse.defaultEvaluateBool());
            assertFalse(sbUnfixed.isFixed());
            assertThrows(VariableNotFixedException.class, sbUnfixed::defaultEvaluateBool);
            assertNotNull(sbTrue.mapSubexpressions(Function.identity()));

            StartAfter saTrue = new StartAfter(late, md.constant(2));
            StartAfter saFalse = new StartAfter(early, md.constant(5));
            StartAfter saUnfixed = new StartAfter(mid, md.constant(3));
            assertTrue(saTrue.isFixed() && saTrue.defaultEvaluateBool());
            assertTrue(saFalse.isFixed() && !saFalse.defaultEvaluateBool());
            assertFalse(saUnfixed.isFixed());
            assertThrows(VariableNotFixedException.class, saUnfixed::defaultEvaluateBool);
            assertNotNull(saTrue.mapSubexpressions(Function.identity()));

            EndBefore ebTrue = new EndBefore(early, md.constant(5));
            EndBefore ebFalse = new EndBefore(late, md.constant(5));
            EndBefore ebUnfixed = new EndBefore(mid, md.constant(5));
            assertTrue(ebTrue.isFixed() && ebTrue.defaultEvaluateBool());
            assertTrue(ebFalse.isFixed() && !ebFalse.defaultEvaluateBool());
            assertFalse(ebUnfixed.isFixed());
            assertThrows(VariableNotFixedException.class, ebUnfixed::defaultEvaluateBool);
            assertNotNull(ebTrue.computeSubexpressions());
            assertThrows(org.maxicp.util.exception.NotYetImplementedException.class,
                    () -> ebTrue.mapSubexpressions(Function.identity()));

            EndAfter eaTrue = new EndAfter(late, md.constant(5));
            EndAfter eaFalse = new EndAfter(early, md.constant(5));
            EndAfter eaUnfixed = new EndAfter(mid, md.constant(5));
            assertTrue(eaTrue.isFixed() && eaTrue.defaultEvaluateBool());
            assertTrue(eaFalse.isFixed() && !eaFalse.defaultEvaluateBool());
            assertFalse(eaUnfixed.isFixed());
            assertThrows(VariableNotFixedException.class, eaUnfixed::defaultEvaluateBool);
            assertNotNull(eaTrue.mapSubexpressions(Function.identity()));

            Present presTrue = new Present(early);
            Present presUnfixed = new Present(opt);
            assertTrue(presTrue.isFixed() && presTrue.defaultEvaluateBool());
            assertFalse(presUnfixed.isFixed());
            assertThrows(VariableNotFixedException.class, presUnfixed::defaultEvaluateBool);
            assertNotNull(presTrue.mapSubexpressions(Function.identity()));
        }
    }

    @Test
    public void testSchedulingCumulFunctionAlgebra() throws Exception {
        try (ModelDispatcher md = Factory.makeModelDispatcher()) {
            IntervalVar i1 = md.intervalVar(0, 5, 2, 7, 2, 2, false);
            IntervalVar i2 = md.intervalVar(0, 5, 2, 7, 2, 2, false);
            IntervalVar i3 = md.intervalVar(0, 5, 2, 7, 2, 2, false);

            CumulFunction p1 = Factory.pulse(i1, 2);
            CumulFunction p2 = Factory.stepAtStart(i2, 3);
            CumulFunction p3 = Factory.stepAtEnd(i1, 4);

            PlusCumulFunction plus = new PlusCumulFunction(p1, p2);
            assertTrue(plus.inScope(i1));
            assertTrue(plus.inScope(i2));
            assertFalse(plus.inScope(i3));
            assertThrows(IllegalArgumentException.class, () -> plus.heightAtStart(i3));
            assertThrows(IllegalArgumentException.class, () -> plus.heightAtEnd(i3));
            assertNotNull(plus.heightAtStart(i1));
            assertNotNull(plus.heightAtStart(i2));
            assertNotNull(plus.heightAtEnd(i1));
            assertNotNull(plus.heightAtEnd(i2));
            PlusCumulFunction plusBoth = new PlusCumulFunction(p1, p3);
            assertNotNull(plusBoth.heightAtStart(i1));
            assertNotNull(plusBoth.heightAtEnd(i1));

            MinusCumulFunction minus = new MinusCumulFunction(p1, p2);
            assertTrue(minus.inScope(i1));
            assertTrue(minus.inScope(i2));
            assertFalse(minus.inScope(i3));
            assertThrows(IllegalArgumentException.class, () -> minus.heightAtStart(i3));
            assertThrows(IllegalArgumentException.class, () -> minus.heightAtEnd(i3));
            assertNotNull(minus.heightAtStart(i1));
            assertNotNull(minus.heightAtStart(i2));
            assertNotNull(minus.heightAtEnd(i1));
            assertNotNull(minus.heightAtEnd(i2));
            MinusCumulFunction minusBoth = new MinusCumulFunction(p1, p3);
            assertNotNull(minusBoth.heightAtStart(i1));
            assertNotNull(minusBoth.heightAtEnd(i1));

            SumCumulFunction sum = new SumCumulFunction(p1, p2, p3);
            assertTrue(sum.inScope(i1));
            assertTrue(sum.inScope(i2));
            assertFalse(sum.inScope(i3));
            assertThrows(IllegalArgumentException.class, () -> sum.heightAtStart(i3));
            assertThrows(IllegalArgumentException.class, () -> sum.heightAtEnd(i3));
            assertNotNull(sum.heightAtStart(i1));
            assertNotNull(sum.heightAtEnd(i1));
        }
    }

    @Test
    public void testConcreteModelProxy() throws Exception {
        try (ModelDispatcher md = Factory.makeModelDispatcher()) {
            IntVar x = md.intVar(0, 5);
            BoolVar b = md.boolVar();
            IntervalVar iv = md.intervalVar(0, 5, 2, 7, 2, 2, false);
            SeqVar sv = md.seqVar(4, 0, 3);

            org.maxicp.modeling.symbolic.Objective symObj = md.minimize(x);
            md.runCP(cp -> {
                ConcreteModelProxy proxy = new ConcreteModelProxy(cp);
                assertNotNull(proxy.getConcreteVar(x));
                assertNotNull(proxy.getConcreteVar(b));
                assertNotNull(proxy.getConcreteVar(iv));
                assertNotNull(proxy.getConcreteVar(sv));
                assertNotNull(proxy.createObjective(symObj));
                assertNotNull(proxy.symbolicCopy());
                assertNotNull(proxy.getConstraints());
                assertSame(md, proxy.getModelProxy());
                assertSame(cp.getStateManager(), proxy.getStateManager());

                // noFixPoint Runnable & Supplier
                ConcreteModelProxy.noFixPoint(md, () -> md.add(Factory.ge(x, 2)));
                assertEquals(2, x.min());
                int val = ConcreteModelProxy.noFixPoint(md, () -> x.min());
                assertEquals(2, val);

                // symbolicExecution collects constraints without mutating concrete model
                SymbolicModel snap = ConcreteModelProxy.symbolicExecution(md, () -> {
                    md.add(Factory.eq(x, 5));
                    assertNotNull(md.getConcreteModel().getConstraints());
                    assertThrows(UnsupportedOperationException.class,
                            () -> md.getConcreteModel().jumpTo(cp.symbolicCopy(), false));
                    assertThrows(UnsupportedOperationException.class,
                            () -> md.getConcreteModel().jumpToChild(cp.symbolicCopy(), false));
                });
                assertNotNull(snap);
                assertEquals(2, x.min());
                assertEquals(5, x.max());

                // jumpTo / jumpToChild via proxy
                ConcreteModel nf = ConcreteModelProxy.noFixPoint(cp);
                nf.add(new org.maxicp.modeling.constraints.ExpressionIsTrue(Factory.le(x, 4)), true);
                SymbolicModel child = cp.symbolicCopy().add(new org.maxicp.modeling.constraints.ExpressionIsTrue(Factory.ge(x, 3)));
                proxy.jumpToChild(child, true);
                assertEquals(3, x.min());
                proxy.jumpTo(cp.symbolicCopy(), true);
                nf.jumpTo(cp.symbolicCopy(), true);
            });
        }
    }
}
