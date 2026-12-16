/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.seqvar;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.maxicp.cp.CPFactory;
import org.maxicp.cp.CPSolverTest;
import org.maxicp.cp.engine.core.CPIntVar;
import org.maxicp.cp.engine.core.CPSeqVar;
import org.maxicp.cp.engine.core.CPSolver;

import static org.junit.jupiter.api.Assertions.*;

public class DistanceTest extends CPSolverTest {

    // the post excludes node 3 (detour 6 + 7 - 5 > 9 - 5), which fixes the sequence to 0 -> 2
    @ParameterizedTest
    @MethodSource("getSolver")
    public void testSequenceFixedDuringPostFixesDistance(CPSolver cp) {
        int[][] dist = {
                {0, 5, 5, 6},
                {5, 0, 4, 3},
                {5, 4, 0, 7},
                {6, 3, 7, 0}};
        CPSeqVar seqVar = CPFactory.makeSeqVar(cp, 4, 0, 2);
        seqVar.exclude(1);
        CPIntVar totalDist = CPFactory.makeIntVar(cp, 0, 9);
        cp.post(new Distance(seqVar, dist, totalDist));
        assertTrue(seqVar.isFixed());
        assertTrue(totalDist.isFixed());
        assertEquals(5, totalDist.min());
    }

}
