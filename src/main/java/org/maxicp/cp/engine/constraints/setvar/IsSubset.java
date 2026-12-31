/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.setvar;

import org.maxicp.cp.engine.core.AbstractCPConstraint;
import org.maxicp.cp.engine.core.CPBoolVar;
import org.maxicp.cp.engine.core.CPConstraint;
import org.maxicp.cp.engine.core.CPSetVar;

/**
 * Reified subset constraint enforcing {@code b <=> (set1 ⊆ set2)}.
 */
public class IsSubset extends AbstractCPConstraint {

    private final CPSetVar set1;
    private final CPSetVar set2;
    private final CPBoolVar b;
    private final int[] values;
    private final CPConstraint subsetConstraint;
    private final CPConstraint notSubsetConstraint;

    /**
     * Creates a constraint that enforces {@code b} to be true if and only if
     * {@code set1} is a subset (not necessarily strict) of {@code set2}.
     *
     * @param b    the reification boolean variable
     * @param set1 the first set variable
     * @param set2 the second set variable
     */
    public IsSubset(CPBoolVar b, CPSetVar set1, CPSetVar set2) {
        super(b.getSolver());
        this.set1 = set1;
        this.set2 = set2;
        this.b = b;
        this.values = new int[Math.max(set1.size(), set2.size())];
        this.subsetConstraint = new Subset(set1, set2);
        this.notSubsetConstraint = new NotSubset(set1, set2);
    }

    @Override
    public void post() {
        if (set1 == set2) {
            b.fix(true);
            setActive(false);
            return;
        }
        set1.propagateOnDomainChange(this);
        set2.propagateOnDomainChange(this);
        set1.card().propagateOnBoundChange(this);
        set2.card().propagateOnBoundChange(this);
        b.propagateOnFix(this);
        propagate();
    }

    /**
     * Detects whether {@code set1 ⊈ set2} is guaranteed by cardinality bounds or because
     * an element in {@code lowerBound(set1)} is outside {@code upperBound(set2)}.
     */
    private boolean detectNotSubset() {
        if (set1.card().min() > set2.card().max()) {
            return true;
        }
        int nIncluded = set1.fillIncluded(values);
        for (int j = 0; j < nIncluded; j++) {
            int v = values[j];
            if (!set2.isIncluded(v) && !set2.isPossible(v)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Detects whether {@code set1 ⊆ set2} is guaranteed because {@code upperBound(set1) ⊆ lowerBound(set2)}
     * (or {@code set1} is forced to be empty).
     */
    private boolean detectSubset() {
        if (set1.card().max() == 0) {
            return true;
        }
        if (set1.nPossible() + set1.nIncluded() > set2.nIncluded() || set1.card().min() > set2.card().max()) {
            return false;
        }
        int nIncluded = set1.fillIncluded(values);
        for (int j = 0; j < nIncluded; j++) {
            if (!set2.isIncluded(values[j])) {
                return false;
            }
        }
        int nPossible = set1.fillPossible(values);
        for (int j = 0; j < nPossible; j++) {
            if (!set2.isIncluded(values[j])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void propagate() {
        if (b.isTrue()) {
            setActive(false);
            getSolver().post(subsetConstraint, false);
        } else if (b.isFalse()) {
            setActive(false);
            getSolver().post(notSubsetConstraint, false);
        } else if (detectNotSubset()) {
            b.fix(false);
            setActive(false);
        } else if (detectSubset()) {
            b.fix(true);
            setActive(false);
        }
    }
}
