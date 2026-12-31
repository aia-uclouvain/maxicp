/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.setvar;

import org.maxicp.cp.engine.core.AbstractCPConstraint;
import org.maxicp.cp.engine.core.CPSetVar;
import org.maxicp.util.exception.InconsistencyException;

/**
 * Constraint that enforces that the first set variable is not a subset of the second set variable
 * ({@code set1 ⊈ set2}).
 */
public class NotSubset extends AbstractCPConstraint {

    private final CPSetVar set1;
    private final CPSetVar set2;
    private final int[] values;

    /**
     * Creates a constraint that enforces that {@code set1} is not a subset of {@code set2}.
     *
     * @param set1 the first set variable
     * @param set2 the second set variable
     */
    public NotSubset(CPSetVar set1, CPSetVar set2) {
        super(set1.getSolver());
        this.set1 = set1;
        this.set2 = set2;
        this.values = new int[Math.max(set1.size(), set2.size())];
    }

    @Override
    public void post() {
        if (set1 == set2) {
            throw new InconsistencyException();
        }
        set1.propagateOnDomainChange(this);
        set2.propagateOnDomainChange(this);
        set1.card().propagateOnBoundChange(this);
        set2.card().propagateOnBoundChange(this);
        // Empty set is always a subset of any set, so set1 must contain at least one element
        set1.card().removeBelow(1);
        propagate();
    }

    @Override
    public void propagate() {
        // Entailed by cardinality: |set1| > |set2| guarantees set1 is not a subset of set2
        if (set1.card().min() > set2.card().max()) {
            setActive(false);
            return;
        }

        // Candidate witnesses that can belong to set1 \ set2 lie in (I1 U P1) \ I2.
        // If any v in I1 is outside upperBound(set2) = I2 U P2, the constraint is entailed.
        int nCandidates = 0;
        int candidate = -1;
        int nIncluded = set1.fillIncluded(values);
        for (int i = 0; i < nIncluded; i++) {
            int v = values[i];
            if (!set2.isIncluded(v) && !set2.isPossible(v)) {
                setActive(false);
                return;
            }
            if (set2.isPossible(v)) {
                nCandidates++;
                candidate = v;
            }
        }

        // Quick cardinality lower bound on |(I1 U P1) \ I2| >= |I1| + |P1| - |I2|
        if (nCandidates >= 2 || set1.nIncluded() + set1.nPossible() - set2.nIncluded() >= 2) {
            return;
        }

        int nPossible = set1.fillPossible(values);
        for (int i = 0; i < nPossible; i++) {
            int v = values[i];
            if (!set2.isIncluded(v)) {
                nCandidates++;
                candidate = v;
                if (nCandidates >= 2) {
                    return;
                }
            }
        }

        if (nCandidates == 1) {
            set1.include(candidate);
            set2.exclude(candidate);
            setActive(false);
        } else if (nCandidates == 0) {
            throw new InconsistencyException();
        }
    }
}
