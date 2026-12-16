/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.modeling;

import org.junit.jupiter.api.Test;
import org.maxicp.ModelDispatcher;
import org.maxicp.modeling.BoolVar;
import org.maxicp.modeling.Factory;
import org.maxicp.modeling.IntVar;
import org.maxicp.modeling.IntervalVar;
import org.maxicp.modeling.SeqVar;
import org.maxicp.modeling.algebra.bool.*;
import org.maxicp.modeling.algebra.integer.*;
import org.maxicp.modeling.algebra.scheduling.CumulFunction;
import org.maxicp.modeling.algebra.scheduling.MinusCumulFunction;
import org.maxicp.modeling.algebra.scheduling.PlusCumulFunction;
import org.maxicp.modeling.algebra.scheduling.SumCumulFunction;
import org.maxicp.search.DFSearch;
import org.maxicp.search.SearchStatistics;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ConcreteCPModelCoverageTest {

    @Test
    public void testEnforceEqualityForAllExpressionTypes() throws Exception {
        try (ModelDispatcher md = Factory.makeModelDispatcher()) {
            IntVar x = md.intVar(Set.of(-2, -1, 1, 2));
            IntVar y = md.intVar(1, 3);
            IntVar z = md.intVar(1, 3);
            BoolVar b = md.boolVar();

            // Target variables equated to each expression type so enforceEqualityIntExpression handles them
            IntVar vAbs = md.intVar(0, 5);
            IntVar vMin = md.intVar(-5, 5);
            IntVar vMax = md.intVar(-5, 5);
            IntVar vSum = md.intVar(-5, 10);
            IntVar vWSum = md.intVar(-10, 10);
            IntVar vCstMul = md.intVar(-10, 10);
            IntVar vMul2 = md.intVar(-10, 10);
            IntVar vMul3 = md.intVar(-20, 20);
            IntVar vMulBin = md.intVar(-5, 5);
            IntVar vDiv = md.intVar(-5, 5);
            IntVar vElem1 = md.intVar(0, 100);
            IntVar vElem1Var = md.intVar(-5, 5);
            IntVar vElem2 = md.intVar(0, 100);
            IntVar vElem2Var = md.intVar(-5, 5);
            IntVar idx = md.intVar(0, 1);

            BoolVar vEq = md.boolVar();
            BoolVar vNeq = md.boolVar();
            BoolVar vLe = md.boolVar();
            BoolVar vGe = md.boolVar();
            BoolVar vOr = md.boolVar();
            BoolVar vAnd = md.boolVar();
            BoolVar vNot = md.boolVar();
            BoolVar vInSet = md.boolVar();
            BoolVar vInSetEmpty = md.boolVar();
            BoolVar vInSetAll = md.boolVar();

            md.add(Factory.eq(vAbs, Factory.abs(x)));
            md.add(Factory.eq(vMin, new Min(new IntExpression[]{x, y})));
            md.add(Factory.eq(vMax, new Max(new IntExpression[]{x, y})));
            md.add(Factory.eq(vSum, Factory.sum(x, y)));
            md.add(Factory.eq(vWSum, new WeightedSum(new IntExpression[]{x, y}, new int[]{2, -1})));
            md.add(Factory.eq(vCstMul, Factory.mul(y, 3)));
            md.add(Factory.eq(vMul2, Factory.mul(x, y)));
            md.add(Factory.eq(vMul3, new Mul(new IntExpression[]{x, y, z})));
            md.add(Factory.eq(vMulBin, new MulBinary(y, b)));
            md.add(Factory.eq(vDiv, Factory.div(y, z)));
            md.add(Factory.eq(vElem1, Factory.get(new int[]{10, 20}, idx)));
            md.add(Factory.eq(vElem1Var, Factory.get(new IntExpression[]{x, y}, idx)));
            md.add(Factory.eq(vElem2, Factory.get(new int[][]{{1, 2}, {3, 4}}, idx, idx)));
            md.add(Factory.eq(vElem2Var, Factory.get(new IntExpression[][]{{x, y}, {y, z}}, idx, idx)));

            md.add(Factory.eq(vEq, Factory.eq(y, z)));
            md.add(Factory.eq(vNeq, Factory.neq(y, z)));
            md.add(Factory.eq(vLe, Factory.le(x, y)));
            md.add(Factory.eq(vGe, Factory.ge(y, z)));
            md.add(Factory.eq(vOr, Factory.or(b, Factory.eq(y, 1))));
            md.add(Factory.eq(vAnd, Factory.and(b, Factory.eq(y, 1))));
            md.add(Factory.eq(vNot, Factory.not(b)));
            md.add(Factory.eq(vInSet, new InSet(y, Set.of(1, 3))));
            md.add(Factory.eq(vInSetEmpty, new InSet(y, Set.of(99))));
            md.add(Factory.eq(vInSetAll, new InSet(y, Set.of(1, 2, 3))));

            // Scheduling & sequence equality expressions (7th arg is isPresent)
            IntervalVar iv1 = md.intervalVar(0, 4, 2, 6, 2, 2, true);
            IntervalVar iv2 = md.intervalVar(0, 4, 2, 6, 2, 2, false);
            IntVar vStart = md.intVar(0, 10);
            IntVar vEnd = md.intVar(0, 10);
            IntVar vLen = md.intVar(0, 10);
            IntVar vStartOr = md.intVar(-1, 10);
            IntVar vEndOr = md.intVar(-1, 10);
            IntVar vLenOr = md.intVar(-1, 10);
            BoolVar vEbs = md.boolVar();
            BoolVar vEb = md.boolVar();
            BoolVar vEa = md.boolVar();
            BoolVar vSb = md.boolVar();
            BoolVar vSa = md.boolVar();
            BoolVar vPres = md.boolVar();

            md.add(Factory.eq(vStart, Factory.start(iv1)));
            md.add(Factory.eq(vEnd, Factory.end(iv1)));
            md.add(Factory.eq(vLen, Factory.length(iv1)));
            md.add(Factory.eq(vStartOr, Factory.startOr(iv2, -1)));
            md.add(Factory.eq(vEndOr, Factory.endOr(iv2, -1)));
            md.add(Factory.eq(vLenOr, Factory.lengthOr(iv2, -1)));
            md.add(Factory.eq(vEbs, new EndBeforeStart(iv1, iv2)));
            md.add(Factory.eq(vEb, new EndBefore(iv1, md.constant(4))));
            md.add(Factory.eq(vEa, new EndAfter(iv1, md.constant(3))));
            md.add(Factory.eq(vSb, new StartBefore(iv1, md.constant(2))));
            md.add(Factory.eq(vSa, new StartAfter(iv1, md.constant(1))));
            md.add(Factory.eq(vPres, new Present(iv2)));

            SeqVar sv = md.seqVar(3, 0, 2);
            BoolVar vReq = md.boolVar();
            md.add(Factory.eq(vReq, sv.isNodeRequired(1)));

            // Cumul functions (pulse, stepAtStart, stepAtEnd, plus, minus, sum)
            CumulFunction cf = new SumCumulFunction(
                    new PlusCumulFunction(Factory.pulse(iv1, 2), Factory.stepAtStart(iv2, 1)),
                    new MinusCumulFunction(Factory.stepAtEnd(iv1, 1), Factory.pulse(iv2, 1))
            );
            md.add(Factory.le(cf, 5));

            org.maxicp.modeling.symbolic.Objective maxObj = md.maximize(vSum);
            org.maxicp.modeling.symbolic.Objective minObj = new org.maxicp.modeling.symbolic.Minimization(vSum);
            md.runCP(cp -> {
                assertEquals(0, vInSetEmpty.max());
                assertEquals(1, vInSetAll.min());
                assertNotNull(cp.createObjective(maxObj));
                assertNotNull(cp.createObjective(minObj));

                // Fix key variables and verify consistency inside onSolution
                DFSearch dfs = cp.dfSearch(org.maxicp.search.Searches.firstFailBinary(x, y, z, b, idx, vStart, vPres, vReq));
                dfs.onSolution(() -> {
                    assertEquals(Math.abs(x.min()), vAbs.min());
                    assertEquals(Math.min(x.min(), y.min()), vMin.min());
                    assertEquals(Math.max(x.min(), y.min()), vMax.min());
                    assertEquals(x.min() + y.min(), vSum.min());
                    assertEquals(2 * x.min() - y.min(), vWSum.min());
                    assertEquals(3 * y.min(), vCstMul.min());
                    assertEquals(x.min() * y.min(), vMul2.min());
                    assertEquals(x.min() * y.min() * z.min(), vMul3.min());
                    assertEquals(y.min() * b.min(), vMulBin.min());
                    assertEquals(y.min() / z.min(), vDiv.min());
                });
                SearchStatistics stats = dfs.solve(s -> s.numberOfSolutions() >= 1);
                assertEquals(1, stats.numberOfSolutions());
            });
        }
    }

    @Test
    public void testInstantiateBoolExpressionPostConcrete() throws Exception {
        try (ModelDispatcher md = Factory.makeModelDispatcher()) {
            IntVar x = md.intVar(0, 5);
            IntVar y = md.intVar(0, 5);
            BoolVar b = md.boolVar();

            md.runCP(cp -> {
                // Posting boolean constraints dynamically after initial construction
                md.add(Factory.eq(md.constant(2), x));
                assertEquals(2, x.min());
                md.add(Factory.neq(md.constant(0), y));
                assertFalse(y.contains(0));
                md.add(Factory.neq(y, md.constant(5)));
                assertFalse(y.contains(5));
                md.add(Factory.le(md.constant(2), y));
                assertEquals(2, y.min());
                md.add(Factory.le(y, md.constant(4)));
                assertEquals(4, y.max());
                md.add(Factory.ge(md.constant(4), y));
                md.add(Factory.ge(y, md.constant(3)));
                assertEquals(3, y.min());
                md.add(Factory.not(b));
                assertEquals(0, b.max());
                md.add(new InSet(y, Set.of(3)));
                assertTrue(y.isFixed());
                assertEquals(3, y.min());
                md.add(Factory.eq(x, Factory.minus(y, 1)));
            });
        }
    }
}
