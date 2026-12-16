/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.scheduling;

import org.maxicp.cp.engine.core.AbstractCPConstraint;
import org.maxicp.cp.engine.core.CPIntVar;
import org.maxicp.cp.engine.core.CPIntervalVar;

/**
 * Constraint enforcing that the start of an interval variable comes before or at a given integer variable:
 * {@code start(interval) <= var} when {@code interval} is present.
 */
public class StartBefore extends AbstractCPConstraint {

    final CPIntervalVar interval;
    final CPIntVar var;

    /**
     * Enforces that the start of an interval comes before or at a given variable
     * @param interval interval to constrain
     * @param var variable before which the interval must come
     */
    public StartBefore(CPIntervalVar interval, CPIntVar var) {
        super(interval.getSolver());
        this.interval = interval;
        this.var = var;
    }

    @Override
    public void post() {
        if (!interval.isAbsent()) {
            interval.propagateOnChange(this);
            var.propagateOnBoundChange(this);
            propagate();
        }
    }

    @Override
    public void propagate() {
        if (interval.isPresent()) {
            // only filters the variable if the interval is present
            var.removeBelow(interval.startMin());
        }
        interval.setStartMax(var.max());
        if (interval.isAbsent() || (interval.startMax() < var.min())) {
            setActive(false);
        }
    }
}

