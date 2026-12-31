/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.seqvar;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.maxicp.ModelDispatcher;
import org.maxicp.cp.CPFactory;
import org.maxicp.cp.CPSolverTest;
import org.maxicp.cp.engine.core.CPIntVar;
import org.maxicp.cp.engine.core.CPSeqVar;
import org.maxicp.cp.engine.core.CPSeqVarViewFlip;
import org.maxicp.cp.engine.core.CPSolver;
import org.maxicp.modeling.Factory;
import org.maxicp.modeling.SeqVar;
import org.maxicp.search.DFSearch;
import org.maxicp.search.Objective;
import org.maxicp.search.SearchStatistics;
import org.maxicp.search.Searches;
import org.maxicp.util.exception.InconsistencyException;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.maxicp.cp.CPFactory.*;
import static org.maxicp.modeling.algebra.sequence.SeqStatus.*;
import static org.maxicp.search.Searches.EMPTY;
import static org.maxicp.search.Searches.branch;

public class BetweenTest extends CPSolverTest {

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testBetweenAdjacentFastPath(CPSolver cp) {
        CPSeqVar seq = makeSeqVar(cp, 6, 0, 5);
        seq.insert(0, 1);
        seq.insert(1, 2);
        // 0 -> 1 -> 2 -> 5
        cp.post(between(seq, 1, 3, 2));
        assertTrue(seq.isNode(3, MEMBER));
        assertEquals(3, seq.memberAfter(1));
        assertEquals(2, seq.memberAfter(3));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testBetweenWithIntermediateMemberLeavesMultipleSlots(CPSolver cp) {
        CPSeqVar seq = makeSeqVar(cp, 6, 0, 5);
        seq.insert(0, 1);
        seq.insert(1, 4);
        seq.insert(4, 2);
        // 0 -> 1 -> 4 -> 2 -> 5
        cp.post(between(seq, 1, 3, 2));
        assertTrue(seq.isNode(3, INSERTABLE_REQUIRED));
        assertEquals(2, seq.nInsert(3));
        assertFalse(seq.hasInsert(0, 3));
        assertTrue(seq.hasInsert(1, 3));
        assertTrue(seq.hasInsert(4, 3));
        assertFalse(seq.hasInsert(2, 3));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testBetweenWithIntermediateMemberAutoInsertsSingleSlot(CPSolver cp) {
        // Case 1: node is POSSIBLE
        CPSeqVar seq1 = makeSeqVar(cp, 6, 0, 5);
        seq1.insert(0, 1);
        seq1.insert(1, 4);
        seq1.insert(4, 2);
        seq1.notBetween(1, 3, 4);
        cp.post(between(seq1, 1, 3, 2));
        assertTrue(seq1.isNode(3, MEMBER));
        assertEquals(3, seq1.memberAfter(4));
        assertEquals(2, seq1.memberAfter(3));

        // Case 2: node is already REQUIRED
        CPSeqVar seq2 = makeSeqVar(cp, 6, 0, 5);
        seq2.insert(0, 1);
        seq2.insert(1, 4);
        seq2.insert(4, 2);
        seq2.require(3);
        seq2.notBetween(1, 3, 4);
        cp.post(between(seq2, 1, 3, 2));
        assertTrue(seq2.isNode(3, MEMBER));
        assertEquals(3, seq2.memberAfter(4));
        assertEquals(2, seq2.memberAfter(3));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testBetweenWithIntermediateMemberNoValidSlotFails(CPSolver cp) {
        // Case 1: node is POSSIBLE with insertions only outside (1, 2)
        CPSeqVar seq1 = makeSeqVar(cp, 6, 0, 5);
        seq1.insert(0, 1);
        seq1.insert(1, 4);
        seq1.insert(4, 2);
        seq1.notBetween(1, 3, 2);
        assertThrows(InconsistencyException.class, () -> cp.post(between(seq1, 1, 3, 2)));

        // Case 2: node is REQUIRED with insertions at (0, 1) and (2, 5) only (0 inside (1, 2))
        CPSeqVar seq2 = makeSeqVar(cp, 6, 0, 5);
        seq2.insert(0, 1);
        seq2.insert(1, 4);
        seq2.insert(4, 2);
        seq2.require(3);
        seq2.notBetween(1, 3, 2);
        assertEquals(2, seq2.nInsert(3));
        assertThrows(InconsistencyException.class, () -> cp.post(between(seq2, 1, 3, 2)));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testBetweenAlreadyMemberInsideAndOutside(CPSolver cp) {
        CPSeqVar seq = makeSeqVar(cp, 6, 0, 5);
        seq.insert(0, 1);
        seq.insert(1, 3);
        seq.insert(3, 4);
        seq.insert(4, 2);
        // 0 -> 1 -> 3 -> 4 -> 2 -> 5
        // 3 is strictly between 1 and 2: satisfied (no-op)
        cp.post(between(seq, 1, 3, 2));
        // 3 is before 4, not between 4 and 5
        assertThrows(InconsistencyException.class, () -> cp.post(between(seq, 4, 3, 5)));
        // 3 is after 1, not between 0 and 1
        assertThrows(InconsistencyException.class, () -> cp.post(between(seq, 0, 3, 1)));
        // 4 is after 3, not between 1 and 3
        assertThrows(InconsistencyException.class, () -> cp.post(between(seq, 1, 4, 3)));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testBetweenInvalidAndDegenerateCases(CPSolver cp) {
        CPSeqVar seq = makeSeqVar(cp, 6, 0, 5);
        seq.insert(0, 1);
        seq.insert(1, 2);
        seq.exclude(4);

        // Non-member endpoints
        assertThrows(IllegalArgumentException.class, () -> seq.between(3, 4, 2));
        assertThrows(IllegalArgumentException.class, () -> seq.between(1, 4, 3));

        // Excluded node
        assertThrows(InconsistencyException.class, () -> cp.post(between(seq, 1, 4, 2)));

        // Degenerate / reversed endpoints
        assertThrows(InconsistencyException.class, () -> cp.post(between(seq, 1, 1, 2)));
        assertThrows(InconsistencyException.class, () -> cp.post(between(seq, 1, 2, 2)));
        assertThrows(InconsistencyException.class, () -> cp.post(between(seq, 1, 3, 1)));
        assertThrows(InconsistencyException.class, () -> cp.post(between(seq, 5, 3, 2)));
        assertThrows(InconsistencyException.class, () -> cp.post(between(seq, 1, 3, 0)));
        assertThrows(InconsistencyException.class, () -> cp.post(between(seq, 2, 3, 1)));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testBetweenViewFlip(CPSolver cp) {
        CPSeqVar seq = makeSeqVar(cp, 6, 0, 5);
        CPSeqVar flipped = new CPSeqVarViewFlip(seq);
        seq.insert(0, 1);
        seq.insert(1, 4);
        seq.insert(4, 2);
        // seq:     0 -> 1 -> 4 -> 2 -> 5
        // flipped: 5 -> 2 -> 4 -> 1 -> 0
        cp.post(between(flipped, 2, 3, 1));
        assertTrue(seq.isNode(3, INSERTABLE_REQUIRED));
        assertEquals(2, seq.nInsert(3));
        assertTrue(seq.hasInsert(1, 3));
        assertTrue(seq.hasInsert(4, 3));
        assertFalse(seq.hasInsert(0, 3));
        assertFalse(seq.hasInsert(2, 3));
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testBetweenAndNotBetweenAreExactComplements(CPSolver cp) {
        // 3 optional customers {1, 2, 3} between start=0 and end=4:
        // total sequences = 1 + 3 + 6 + 6 = 16
        CPSeqVar seq = makeSeqVar(cp, 5, 0, 4);
        int[] nodes = new int[5];
        int[] inserts = new int[5];
        Set<String> seen = new HashSet<>();

        DFSearch dfs = makeDfs(cp, () -> {
            if (seq.isFixed()) return EMPTY;
            int nInsertable = seq.fillNode(nodes, INSERTABLE);
            int node = nodes[0];
            int nInsert = seq.fillInsert(node, inserts);
            int pred = inserts[0];
            int succ = seq.memberAfter(pred);
            return branch(
                    () -> cp.post(between(seq, pred, node, succ)),
                    () -> cp.post(notBetween(seq, pred, node, succ))
            );
        });
        dfs.onSolution(() -> assertTrue(seen.add(seq.membersOrdered())));
        SearchStatistics stats = dfs.solve();
        assertTrue(stats.isCompleted());
        assertEquals(16, stats.numberOfSolutions());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testModelingBetweenConstraint(CPSolver cp) {
        ModelDispatcher model = Factory.makeModelDispatcher();
        SeqVar seq = model.seqVar(6, 0, 5);

        Set<String> seen = new HashSet<>();
        int[] ordered = new int[6];
        model.runCP(solver -> {
            model.add(Factory.insert(seq, 0, 1));
            model.add(Factory.insert(seq, 1, 4));
            model.add(Factory.insert(seq, 4, 2));
            model.add(Factory.between(seq, 1, 3, 2));

            DFSearch dfs = solver.dfSearch(Searches.firstFailBinary(seq));
            dfs.onSolution(() -> {
                int len = seq.fillNode(ordered, MEMBER_ORDERED);
                String repr = Arrays.toString(Arrays.copyOf(ordered, len));
                assertTrue(repr.equals("[0, 1, 3, 4, 2, 5]")
                        || repr.equals("[0, 1, 4, 3, 2, 5]"));
                assertTrue(seen.add(repr));
            });
            SearchStatistics stats = dfs.solve();
            assertEquals(2, stats.numberOfSolutions());
        });
        assertEquals(2, seen.size());
    }

    /**
     * Metric 6-node instance reproducing issue #68:
     * Base partial sequence: 0 -> 1 -> 2 -> 5 (distance 20).
     * Node 3 has 2 insertions: (0, 1) and (1, 2); node 4 has 3 insertions: (0, 1), (1, 2), (2, 5).
     * - First branch (3 between 0 and 1) finds best tour 0 -> 3 -> 1 -> 4 -> 2 -> 5 (distance 36).
     * - Backtracking to 0 -> 1 -> 2 -> 5 with bound totalDist <= 35 (maxDetour = 15):
     *   node 4 has detour 16 at (0, 1) and 20 at (2, 5), so both are pruned and 4 is forced
     *   between 1 and 2 (0 -> 1 -> 4 -> 2 -> 5, detour 8).
     * - Second branch (3 between 1 and 2) must explore both 0 -> 1 -> 3 -> 4 -> 2 -> 5 (distance 32)
     *   and the true optimum 0 -> 1 -> 4 -> 3 -> 2 -> 5 (distance 28).
     */
    private static int[][] issue68DistMatrix() {
        int[][] coords = {
                {0, 0},  // 0: start depot
                {0, 6},  // 1
                {8, 4},  // 2
                {4, 4},  // 3
                {4, 10}, // 4
                {8, 0}   // 5: end depot
        };
        int n = coords.length;
        int[][] dist = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dist[i][j] = Math.abs(coords[i][0] - coords[j][0])
                        + Math.abs(coords[i][1] - coords[j][1]);
            }
        }
        return dist;
    }

    private static CPSeqVar setupIssue68Model(CPSolver cp, int[][] dist, CPIntVar totalDist) {
        CPSeqVar tour = makeSeqVar(cp, 6, 0, 5);
        for (int i = 1; i <= 4; i++) {
            tour.require(i);
        }
        // Place 1 and 2 so the root partial sequence is 0 -> 1 -> 2 -> 5
        tour.insert(0, 1);
        tour.insert(1, 2);
        // Restrict 3 to (0, 1) and (1, 2) so nInsert(3) = 2 < nInsert(4) = 3
        tour.notBetween(2, 3, 5);
        cp.post(new Distance(tour, dist, totalDist));
        return tour;
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testIssue68BoundPropagationForcesNode4Between1And2(CPSolver cp) {
        int[][] dist = issue68DistMatrix();
        CPIntVar totalDist = makeIntVar(cp, 0, 100);
        CPSeqVar tour = setupIssue68Model(cp, dist, totalDist);

        assertEquals(2, tour.nInsert(3));
        assertEquals(3, tour.nInsert(4));
        assertEquals("0 -> 1 -> 2 -> 5", tour.membersOrdered());

        // Propagating bound totalDist <= 35 must force node 4 between 1 and 2
        cp.post(le(totalDist, 35));
        assertTrue(tour.isNode(4, MEMBER));
        assertEquals("0 -> 1 -> 4 -> 2 -> 5", tour.membersOrdered());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testIssue68FirstFailBinaryFindsOptimum(CPSolver cp) {
        int[][] dist = issue68DistMatrix();
        CPIntVar totalDist = makeIntVar(cp, 0, 100);
        CPSeqVar tour = setupIssue68Model(cp, dist, totalDist);

        Objective obj = cp.minimize(totalDist);
        DFSearch dfs = makeDfs(cp, Searches.firstFailBinary(tour));
        AtomicInteger best = new AtomicInteger(Integer.MAX_VALUE);
        dfs.onSolution(() -> best.set(totalDist.min()));

        SearchStatistics stats = dfs.optimize(obj);
        assertTrue(stats.isCompleted());
        assertEquals(28, best.get());
    }

    @ParameterizedTest
    @MethodSource("getSolver")
    public void testIssue68BranchesInsertingNodeFindsOptimum(CPSolver cp) {
        int[][] dist = issue68DistMatrix();
        CPIntVar totalDist = makeIntVar(cp, 0, 100);
        CPSeqVar tour = setupIssue68Model(cp, dist, totalDist);

        SeqVar[] routes = new SeqVar[]{tour};
        int[] customers = new int[]{1, 2, 3, 4};
        Function<Integer, Runnable[]> branchGen = Searches.branchesInsertingNode(routes, dist).get();

        // Order insertion branches with (0, 1) before (1, 2) by custom cost so branch 0 finds 36 first
        Function<Integer, Runnable[]> branchGenFirst0Then1 = Searches.branchesInsertingNode(
                routes, (pred, node, succ) -> pred
        ).get();

        // Check default detour-ordered branchesInsertingNode
        cp.getStateManager().saveState();
        {
            Objective obj = cp.minimize(totalDist);
            DFSearch dfs = makeDfs(cp, () -> {
                var optNode = Searches.nodeSelector(routes, customers, SeqVar::nInsert);
                return optNode.isEmpty() ? EMPTY : branchGen.apply(optNode.getAsInt());
            });
            AtomicInteger best = new AtomicInteger(Integer.MAX_VALUE);
            dfs.onSolution(() -> best.set(totalDist.min()));
            SearchStatistics stats = dfs.optimize(obj);
            assertTrue(stats.isCompleted());
            assertEquals(28, best.get());
        }
        cp.getStateManager().restoreState();

        // Check order forcing (0, 1) before (1, 2) so bound 36 triggers node 4 insertion before branch 2
        {
            Objective obj = cp.minimize(totalDist);
            DFSearch dfs = makeDfs(cp, () -> {
                var optNode = Searches.nodeSelector(routes, customers, SeqVar::nInsert);
                return optNode.isEmpty() ? EMPTY : branchGenFirst0Then1.apply(optNode.getAsInt());
            });
            AtomicInteger best = new AtomicInteger(Integer.MAX_VALUE);
            dfs.onSolution(() -> best.set(totalDist.min()));
            SearchStatistics stats = dfs.optimize(obj);
            assertTrue(stats.isCompleted());
            assertEquals(28, best.get());
        }
    }
}
