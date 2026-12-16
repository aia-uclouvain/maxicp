/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.scheduling;

import org.maxicp.cp.CPFactory;
import org.maxicp.cp.engine.core.AbstractCPConstraint;
import org.maxicp.cp.engine.core.CPBoolVar;
import org.maxicp.cp.engine.core.CPIntervalVar;

/**
 * Binary NoOverlap constraint enforcing that two interval variables {@code A} and {@code B}
 * do not overlap in time when both are present.
 */
public class NoOverlapBinary extends AbstractCPConstraint {
    final CPBoolVar before;
    final CPBoolVar after;
    final CPIntervalVar A, B;

    /**
     * Creates a binary non-overlapping constraint between two interval variables {@code A} and {@code B}.
     *
     * @param A the first interval variable
     * @param B the second interval variable
     */
    public NoOverlapBinary(CPIntervalVar A, CPIntervalVar B) {
        super(A.getSolver());
        this.A = A;
        this.B = B;
        this.before = CPFactory.makeBoolVar(getSolver());
        this.after = CPFactory.not(before);
    }

    @Override
    public void post() {
        if (!A.isAbsent() && !B.isAbsent()) {
            A.propagateOnChange(this);
            B.propagateOnChange(this);
            before.propagateOnFix(this);
            propagate();
        }
    }

    @Override
    public void propagate() {
        if (A.isPresent() && B.isPresent()) {
            if (A.endMin() > B.startMax() || before.isFalse()) {
                // B << A
                before.fix(false);
                A.setStartMin(B.endMin());
                B.setEndMax(A.startMax());
            }
            if (B.endMin() > A.startMax() || before.isTrue()) {
                // A << B
                // A = [5..10] -> [10..15]
                // B = [12..13] -> [13..14]
                before.fix(true);
                B.setStartMin(A.endMin());
                A.setEndMax(B.startMax());
            }
        }
        if (A.isAbsent() || B.isAbsent()) {
            setActive(false);
        }
    }
}
