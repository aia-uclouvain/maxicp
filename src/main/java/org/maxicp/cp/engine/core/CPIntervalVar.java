/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.core;

import org.maxicp.modeling.concrete.ConcreteIntervalVar;

/**
 * Conditional task interval variable managed by a {@link CPSolver}, representing
 * an optional or mandatory scheduling activity with start, end, length, and presence status.
 *
 * @author Pierre Schaus
 */
public interface CPIntervalVar extends CPVar, ConcreteIntervalVar {

    /**
     * Returns the solver in which this interval variable was created.
     *
     * @return the solver owning this variable
     */
    CPSolver getSolver();

    public boolean isFixed();

    /**
     * Registers a constraint to be propagated whenever any bound or status of this interval changes.
     *
     * @param c the constraint to notify on change
     */
    void propagateOnChange(CPConstraint c);

    int startMin();

    int startMax();

    int endMin();

    int endMax();

    int lengthMin();

    int lengthMax();

    boolean isPresent();

    boolean isAbsent();

    boolean isOptional();

    /**
     * Returns a boolean variable linked to the presence status of the interval (true if present, false if absent).
     *
     * @return boolean variable representing whether the interval is present
     */
    CPBoolVar status();

    /**
     * Tightens the earliest start time of this interval.
     *
     * @param v the new lower bound on the start time
     */
    void setStartMin(int v);

    /**
     * Tightens the latest start time of this interval.
     *
     * @param v the new upper bound on the start time
     */
    void setStartMax(int v);

    /**
     * Fixes the start time of this interval.
     *
     * @param v the start time to assign
     */
    void setStart(int v);

    /**
     * Tightens the earliest end time of this interval.
     *
     * @param v the new lower bound on the end time
     */
    void setEndMin(int v);

    /**
     * Tightens the latest end time of this interval.
     *
     * @param v the new upper bound on the end time
     */
    void setEndMax(int v);

    /**
     * Fixes the end time of this interval.
     *
     * @param v the end time to assign
     */
    void setEnd(int v);

    /**
     * Tightens the minimum length (duration) of this interval.
     *
     * @param v the new lower bound on the length
     */
    void setLengthMin(int v);

    /**
     * Tightens the maximum length (duration) of this interval.
     *
     * @param v the new upper bound on the length
     */
    void setLengthMax(int v);

    /**
     * Fixes the length (duration) of this interval.
     *
     * @param v the length to assign
     */
    void setLength(int v);

    /**
     * Marks this interval as present.
     */
    void setPresent();

    /**
     * Marks this interval as absent.
     */
    void setAbsent();

    int slack();
}
