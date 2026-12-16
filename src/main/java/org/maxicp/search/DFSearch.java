/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.search;

import org.maxicp.modeling.ModelProxy;
import org.maxicp.state.StateManager;
import org.maxicp.util.exception.InconsistencyException;

import java.util.Stack;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Depth-First Search Branch and Bound implementation
 */
public class DFSearch extends RunnableSearchMethod {

    private static final DFSListener EMPTY_LISTENER = new DFSListener(){};
    private DFSListener dfsListener = EMPTY_LISTENER;

    /**
     * Sets the listener notified of search tree events (branches, solutions, failures, state changes).
     *
     * @param listener the DFS listener to install
     */
    public void setDFSListener(DFSListener listener) {
        this.dfsListener = listener;
    }

    private void notifySolution(int nodeId, int parentId) {
        dfsListener.solution(nodeId, parentId);
    }

    private void notifyFailure(int nodeId, int parentId) {
        dfsListener.fail(nodeId, parentId);
    }

    private void notifyBranch(int nodeId, int parentId) {
        dfsListener.branch(nodeId, parentId);
    }

    private void notifyBranchAction(Runnable action) {
        dfsListener.branchingAction(action);
    }

    private void notifySaveState() {
        dfsListener.saveState(sm);
    }

    private void notifyRestoreState() {
        dfsListener.restoreState(sm);
    }

    private int currNodeId = -1;

    /**
     * Creates a depth-first search backed by the given state manager and branching strategy.
     *
     * @param sm        the state manager used for backtracking
     * @param branching the branching supplier producing alternative actions at each node
     */
    public DFSearch(StateManager sm, Supplier<Runnable[]> branching) {
        super(sm, branching);
    }

    /**
     * Creates a depth-first search from a model proxy and branching strategy.
     *
     * @param modelProxy the model proxy providing the concrete model's state manager
     * @param branching  the branching supplier producing alternative actions at each node
     */
    public DFSearch(ModelProxy modelProxy, Supplier<Runnable[]> branching) { super(modelProxy.getConcreteModel().getStateManager(), branching); }

    // solution to DFS with explicit stack
    private void expandNode(Stack<Runnable> alternatives, SearchStatistics statistics, Runnable onNodeVisit, int parentId) {
        Runnable[] alts = branching.get();
        if (alts.length == 0) {
            statistics.incrSolutions();
            notifySolution(currNodeId++, parentId);
            notifySolution(statistics);
        } else {
            for (int i = alts.length - 1; i >= 0; i--) {
                int nodeId = currNodeId++;
                Runnable a = alts[i];
                alternatives.push(() -> {
                    notifyRestoreState();
                    sm.restoreState();
                });
                alternatives.push(() -> {
                    statistics.incrNodes();
                    try {
                        notifyBranchAction(a);
                        onNodeVisit.run();
                        a.run();
                        notifyBranch(nodeId, parentId);
                        expandNode(alternatives, statistics, onNodeVisit, nodeId);
                    } catch (InconsistencyException e) {
                        notifyFailure(nodeId, parentId);
                        throw e;
                    }
                });
                alternatives.push(() -> {
                    notifySaveState();
                    sm.saveState();
                });
            }
        }
    }

    @Override
    protected void startSolve(SearchStatistics statistics, Predicate<SearchStatistics> limit, Runnable onNodeVisit) {
        currNodeId = -1;
        long t0 = System.currentTimeMillis();
        Stack<Runnable> alternatives = new Stack<Runnable>();
        expandNode(alternatives, statistics, onNodeVisit, currNodeId);
        while (!alternatives.isEmpty()) {
            statistics.setTimeInMillis(System.currentTimeMillis() - t0);
            if (limit.test(statistics)) {
                throw new StopSearchException();
            }
            try {
                alternatives.pop().run();
            } catch (InconsistencyException e) {
                statistics.incrFailures();
                notifyFailure(statistics);
            }
        }
    }


    /**
     * Starts the search while notifying the given {@link DFSListener}.
     *
     * @param dfsListener the listener to record or observe DFS events
     * @return the search statistics
     */
    public SearchStatistics solve(DFSListener dfsListener) {
        dfsListener.clear();
        setDFSListener(dfsListener);
        SearchStatistics stats = super.solve();
        setDFSListener(EMPTY_LISTENER);
        return stats;
    }

    /**
     * Optimizes the given objective while notifying the given {@link DFSListener}.
     *
     * @param obj         the objective to optimize
     * @param dfsListener the listener to record or observe DFS events
     * @return the search statistics
     */
    public SearchStatistics optimize(Objective obj, DFSListener dfsListener) {
        dfsListener.clear();
        setDFSListener(dfsListener);
        SearchStatistics stats = super.optimize(obj);
        setDFSListener(EMPTY_LISTENER);
        return stats;
    }

    /**
     * Optimizes the given objective subject to an initial closure, stopping predicate, and {@link DFSListener}.
     *
     * @param objToTighten the objective to optimize
     * @param dfsListener  the listener to record or observe DFS events
     * @param limit        stopping predicate evaluated during search
     * @param subjectTo    closure executed before starting the search
     * @return the search statistics
     */
    public SearchStatistics optimizeSubjectTo(Objective objToTighten, DFSListener dfsListener, Predicate<SearchStatistics> limit, Runnable subjectTo) {
        dfsListener.clear();
        setDFSListener(dfsListener);
        SearchStatistics stats = super.optimizeSubjectTo(objToTighten, limit, subjectTo);
        setDFSListener(EMPTY_LISTENER);
        return stats;
    }
}
