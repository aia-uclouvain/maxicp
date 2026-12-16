/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.search;

import org.junit.jupiter.api.Test;
import org.maxicp.ModelDispatcher;
import org.maxicp.cp.CPFactory;
import org.maxicp.cp.engine.core.CPIntVar;
import org.maxicp.cp.engine.core.CPSolver;
import org.maxicp.modeling.Factory;
import org.maxicp.modeling.IntVar;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

public class SearchUtilitiesTest {

    @Test
    public void testLimitedDepthBranching() {
        CPSolver cp = CPFactory.makeSolver();
        CPIntVar[] x = CPFactory.makeIntVarArray(cp, 4, 0, 1);

        assertThrows(IllegalArgumentException.class,
                () -> new LimitedDepthBranching(Searches.firstFailBinary(x), -1));

        // Max depth 0 -> no branching, 1 leaf
        DFSearch dfs0 = CPFactory.makeDfs(cp, new LimitedDepthBranching(Searches.firstFailBinary(x), 0));
        SearchStatistics stats0 = dfs0.solve();
        assertEquals(1, stats0.numberOfSolutions());
        assertEquals(0, stats0.numberOfNodes());

        // Max depth 2 on 4 binary vars -> 2^2 = 4 leaves
        DFSearch dfs2 = CPFactory.makeDfs(cp, new LimitedDepthBranching(Searches.firstFailBinary(x), 2));
        SearchStatistics stats2 = dfs2.solve();
        assertEquals(4, stats2.numberOfSolutions());
    }

    @Test
    public void testDFSTreeRecorderAndTreeTikz() {
        CPSolver cp = CPFactory.makeSolver();
        CPIntVar[] x = CPFactory.makeIntVarArray(cp, 3, 0, 2);
        cp.post(CPFactory.allDifferent(x));

        DFSearch dfs = CPFactory.makeDfs(cp, Searches.firstFailBinary(x));
        DFSTreeRecorder recorder = new DFSTreeRecorder();
        dfs.setDFSListener(recorder);
        SearchStatistics stats = dfs.solve();
        assertEquals(6, stats.numberOfSolutions());

        // Also test edge-labeled overloads directly
        DFSTreeRecorder labeled = new DFSTreeRecorder();
        labeled.branch(0, labeled.root, "x=0");
        labeled.solution(1, 0, "y=1");
        labeled.fail(2, 0, "y=2");
        labeled.branch(3, labeled.root, "x=1");
        labeled.fail(4, 3);
        labeled.solution(5, 3);
        assertTrue(labeled.toString().contains("SearchTree"));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream prevOut = System.out;
        try {
            System.setOut(new PrintStream(out, true));
            recorder.toTikz();
            labeled.toTikz(1.5, 1.2, 2.0, 4.0);
        } finally {
            System.setOut(prevOut);
        }
        String tikz = out.toString();
        assertTrue(tikz.contains("\\begin{tikzpicture}"));
        assertTrue(tikz.contains("\\end{tikzpicture}"));
        assertTrue(tikz.contains("x=0"));
    }

    @Test
    public void testCartesianSpaceEvaluator() throws Exception {
        try (ModelDispatcher md = Factory.makeModelDispatcher()) {
            IntVar[] vars = new IntVar[]{
                    md.intVar(0, 1), // size 2
                    md.intVar(0, 4)  // size 5
            };
            double expected = Math.log(2) + Math.log(5);
            assertEquals(expected, CartesianSpaceEvaluator.evaluate(vars), 1e-9);
        }
    }

    @Test
    public void testSearchStatisticsMethods() {
        SearchStatistics s1 = new SearchStatistics();
        SearchStatistics s2 = new SearchStatistics();
        assertEquals(s1, s1);
        assertEquals(s1, s2);
        assertNotEquals(s1, null);
        assertNotEquals(s1, "not a stats object");

        s1.incrNodes();
        s1.incrFailures();
        s1.incrSolutions();
        s1.setCompleted();
        s1.setTimeInMillis(42);
        assertEquals(1, s1.numberOfNodes());
        assertEquals(1, s1.numberOfFailures());
        assertEquals(1, s1.numberOfSolutions());
        assertTrue(s1.isCompleted());
        assertEquals(42, s1.timeInMillis());
        assertNotEquals(s1, s2);
        assertEquals(s2.hashCode(), new SearchStatistics().hashCode());
        assertTrue(s1.toString().contains("#sols : 1"));
    }
}
