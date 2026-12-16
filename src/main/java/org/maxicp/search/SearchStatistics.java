/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.search;

import java.util.Objects;

/**
 * Statistics collected during the
 * execution of
 * {@link DFSearch#solve()} and
 * {@link DFSearch#optimize(Objective)}
 */
public class SearchStatistics {

    private int nFailures = 0;
    private int nNodes = 0;
    private int nSolutions = 0;
    private boolean completed = false;
    private long timeInMillis = 0;

    /**
     * Creates a new empty {@code SearchStatistics} instance with all counters initialized to zero.
     */
    public SearchStatistics() {
    }

    @Override
    public String toString() {
        return "\n\t#choice: " + nNodes
                + "\n\t#fail: " + nFailures
                + "\n\t#sols : " + nSolutions
                + "\n\tcompleted : " + completed
                + "\n\ttime(ms) : " + timeInMillis + "\n";
    }

    /**
     * Increments the number of failures recorded during search.
     */
    public void incrFailures() {
        nFailures++;
    }

    /**
     * Increments the number of choice nodes visited during search.
     */
    public void incrNodes() {
        nNodes++;
    }

    /**
     * Increments the number of solutions found during search.
     */
    public void incrSolutions() {
        nSolutions++;
    }

    /**
     * Marks the search as having explored the entire search space.
     */
    public void setCompleted() {
        completed = true;
    }

    /**
     * Returns the number of failures encountered.
     *
     * @return the failure count
     */
    public int numberOfFailures() {
        return nFailures;
    }

    /**
     * Returns the number of choice nodes visited.
     *
     * @return the node count
     */
    public int numberOfNodes() {
        return nNodes;
    }

    /**
     * Returns the number of solutions found.
     *
     * @return the solution count
     */
    public int numberOfSolutions() {
        return nSolutions;
    }

    /**
     * Returns whether the search completed exploring the search space.
     *
     * @return {@code true} if the search completed, {@code false} if stopped early
     */
    public boolean isCompleted() {
        return completed;
    }

    /**
     * Sets the elapsed search time in milliseconds.
     *
     * @param timeInMillis the elapsed time in milliseconds
     */
    public void setTimeInMillis(long timeInMillis) {
        this.timeInMillis = timeInMillis;
    }

    /**
     * Returns the elapsed search time in milliseconds.
     *
     * @return the elapsed time in milliseconds
     */
    public long timeInMillis() {
        return timeInMillis;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SearchStatistics that = (SearchStatistics) o;
        return nFailures == that.nFailures && nNodes == that.nNodes && nSolutions == that.nSolutions && completed == that.completed;
    }

    @Override
    public int hashCode() {
        return Objects.hash(nFailures, nNodes, nSolutions, completed);
    }
}
