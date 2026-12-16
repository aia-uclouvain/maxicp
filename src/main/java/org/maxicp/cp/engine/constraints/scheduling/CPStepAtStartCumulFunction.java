/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.scheduling;

import org.maxicp.cp.engine.core.CPIntVar;
import org.maxicp.cp.engine.core.CPIntervalVar;
import org.maxicp.cp.engine.core.CPIntervalVarImpl;
import org.maxicp.cp.engine.core.CPSolver;
import org.maxicp.Constants;
import org.maxicp.modeling.IntervalVar;

import java.util.List;

import static org.maxicp.cp.CPFactory.*;

/**
 * CP implementation of a Step at Start Cumulative Function
 *
 * @author Pierre Schaus, Charles Thomas, Augustin Delecluse
 */
public class CPStepAtStartCumulFunction implements CPCumulFunction {
    public final CPIntervalVar var;
    private final CPIntervalVar dummy;
    public CPIntVar height;

    /**
     * Creates a step-at-start cumulative function for an interval variable with step height in {@code [hMin, hMax]}.
     *
     * @param var  the interval variable at the start of which the step occurs
     * @param hMin the minimum step height (must be {@code > 0})
     * @param hMax the maximum step height (must be {@code >= hMin})
     */
    public CPStepAtStartCumulFunction(CPIntervalVar var, int hMin, int hMax) {
        if (hMin > hMax) throw new IllegalArgumentException("hMin > hMax: " + hMin + " > " + hMax);
        if (hMin <= 0) throw new IllegalArgumentException("hMin <= 0: " + hMin);

        CPSolver cp = var.getSolver();
        int sMin = Math.min(0, var.startMin());
        int horizon = Math.max(Constants.HORIZON, var.endMax());
        dummy = new CPIntervalVarImpl(cp, sMin, horizon, horizon, horizon, 0, horizon - sMin);
        cp.post(eq(var.status(), dummy.status()));
        cp.post(startAtStart(var,dummy));
        this.var = var;
        height = makeIntVar(var.getSolver(), hMin, hMax);
    }

    /**
     * Creates a step-at-start cumulative function for an interval variable with fixed step height {@code h}.
     *
     * @param var the interval variable at the start of which the step occurs
     * @param h   the fixed step height (must be {@code > 0})
     */
    public CPStepAtStartCumulFunction(CPIntervalVar var, int h) {
        this(var, h, h);
    }

    @Override
    public List<Activity> flatten(boolean positive) {
        return List.of(new Activity(dummy, positive ? height : minus(height)));
    }

    @Override
    public boolean inScope(IntervalVar interval) {
        return var == interval;
    }

    @Override
    public CPIntVar heightAtStart(IntervalVar interval) {
        if (interval != var) throw new IllegalArgumentException("this interval is not present in the function");
        CPIntVar y = mul(height, ((CPIntervalVar) interval).status());
        return y;
    }

    @Override
    public CPIntVar heightAtEnd(IntervalVar interval) {
        if (interval != var) throw new IllegalArgumentException("this interval is not present in the function");
        CPIntVar y = mul(height, ((CPIntervalVar) interval).status());
        return y;
    }
}