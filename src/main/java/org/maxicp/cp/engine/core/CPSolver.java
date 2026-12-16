/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.core;

import org.maxicp.ModelDispatcher;
import org.maxicp.modeling.ModelProxy;
import org.maxicp.search.DFSearch;
import org.maxicp.search.IntObjective;
import org.maxicp.search.Objective;
import org.maxicp.search.blackbox.BlackBoxSearch;
import org.maxicp.state.StateManaged;
import org.maxicp.util.exception.InconsistencyException;

/**
 * Core Constraint Programming solver interface managing constraint posting,
 * fix-point propagation, objectives, and reversible state.
 */
public interface CPSolver extends StateManaged {

    /**
     * Posts the constraint, that is call {@link CPConstraint#post()} and
     * computes the fix-point.
     * A {@link InconsistencyException} is thrown
     * if by posting the constraint it is proven that there is no solution.
     *
     * @param c the constraint to be posted
     */
    void post(CPConstraint c);

    /**
     * Schedules the constraint to be propagated by the fix-point.
     *
     * @param c the constraint to be scheduled
     */
    void schedule(CPConstraint c);

    /**
     * Posts the constraint that is call {@link CPConstraint#post()}
     * and optionally computes the fix-point.
     * A {@link InconsistencyException} is thrown
     * if by posting the constraint it is proven that there is no solution.
     * 
     * @param c               the constraint to be posted
     * @param enforceFixPoint is one wants to compute the fix-point after
     */
    void post(CPConstraint c, boolean enforceFixPoint);

    /**
     * Computes the fix-point with all the scheduled constraints.
     */
    void fixPoint();

    /**
     * Adds a listener called whenever the fix-point.
     *
     * @param listener the listener that is called whenever the fix-point is started
     */
    void onFixPoint(Runnable listener);

    /**
     * Creates a minimization objective on the given variable.
     *
     * @param x the variable to minimize
     * @return an objective that can minimize x
     * @see DFSearch#optimize(Objective)
     */
    IntObjective minimize(CPIntVar x);

    /**
     * Creates a maximization objective on the given variable.
     *
     * @param x the variable to maximize
     * @return an objective that can maximize x
     * @see DFSearch#optimize(Objective)
     */
    IntObjective maximize(CPIntVar x);

    /**
     * Forces the boolean variable to be true and then
     * computes the fix-point.
     *
     * @param b the variable that must be set to true
     */
    void post(CPBoolVar b);

    /**
     * Forces the boolean variable to be true and then
     * optionally computes the fix-point.
     *
     * @param b               the variable that must be set to true
     * @param enforceFixPoint whether to compute the fix-point after posting
     */
    void post(CPBoolVar b, boolean enforceFixPoint);

    /**
     * Returns the {@link ModelProxy} associated with this {@code CPSolver}, if any.
     *
     * @return the associated model proxy, or {@code null} if none
     */
    ModelProxy getModelProxy();

    /**
     * Creates a black-box search that automatically discovers the solver's decision variables.
     *
     * @return a configured {@link BlackBoxSearch} instance
     */
    default BlackBoxSearch blackBoxSearch() {
        if (getModelProxy() instanceof ModelDispatcher md) {
            return md.blackBoxSearch();
        }
        throw new UnsupportedOperationException("BlackBoxSearch requires a ModelDispatcher proxy");
    }

    /**
     * Creates a black-box search over the specified integer variables.
     *
     * @param vars the integer decision variables
     * @return a configured {@link BlackBoxSearch} instance
     */
    default BlackBoxSearch blackBoxSearch(CPIntVar... vars) {
        if (getModelProxy() instanceof ModelDispatcher md) {
            return md.blackBoxSearch(vars);
        }
        throw new UnsupportedOperationException("BlackBoxSearch requires a ModelDispatcher proxy");
    }

    /**
     * Creates a black-box search over the specified interval variables.
     *
     * @param intervals the interval decision variables
     * @return a configured {@link BlackBoxSearch} instance
     */
    default BlackBoxSearch blackBoxSearch(CPIntervalVar... intervals) {
        if (getModelProxy() instanceof ModelDispatcher md) {
            return md.blackBoxSearch(intervals);
        }
        throw new UnsupportedOperationException("BlackBoxSearch requires a ModelDispatcher proxy");
    }

    /**
     * Creates a black-box search over the specified 2D matrix of interval variables.
     *
     * @param intervals the 2D array of interval decision variables
     * @return a configured {@link BlackBoxSearch} instance
     */
    default BlackBoxSearch blackBoxSearch(CPIntervalVar[][] intervals) {
        if (getModelProxy() instanceof ModelDispatcher md) {
            return md.blackBoxSearch(intervals);
        }
        throw new UnsupportedOperationException("BlackBoxSearch requires a ModelDispatcher proxy");
    }
}
