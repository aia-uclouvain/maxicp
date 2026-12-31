/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.setvar;

import org.maxicp.cp.engine.constraints.LessOrEqual;
import org.maxicp.cp.engine.core.AbstractCPConstraint;
import org.maxicp.cp.engine.core.CPSetVar;

/**
 * Constraint that enforces that one set variable is a subset of another set variable
 * ({@code set1 ⊆ set2}).
 */
public class Subset extends AbstractCPConstraint {

    private final CPSetVar set1;
    private final CPSetVar set2;
    private final int[] values;

    /**
     * Creates a constraint that enforces that {@code set1} is a subset of {@code set2}.
     *
     * @param set1 the first set variable
     * @param set2 the second set variable
     */
    public Subset(CPSetVar set1, CPSetVar set2) {
        super(set1.getSolver());
        this.set1 = set1;
        this.set2 = set2;
        this.values = new int[Math.max(set1.size(), set2.size())];
    }

    @Override
    public void post() {
        if (set1 == set2) {
            setActive(false);
            return;
        }
        // Exclude from set1 any element outside set2's upper bound (handles differing universes)
        int nIncluded = set1.fillIncluded(values);
        for (int i = 0; i < nIncluded; i++) {
            int v = values[i];
            if (!set2.isIncluded(v) && !set2.isPossible(v)) {
                set1.exclude(v);
            }
        }
        int nPossible = set1.fillPossible(values);
        for (int i = 0; i < nPossible; i++) {
            int v = values[i];
            if (!set2.isIncluded(v) && !set2.isPossible(v)) {
                set1.exclude(v);
            }
        }
        set1.propagateOnDomainChange(this);
        set2.propagateOnDomainChange(this);
        getSolver().post(new LessOrEqual(set1.card(), set2.card()), false);
        propagate();
    }

    @Override
    public void propagate() {
        // Exclude from set1 all values excluded from set2
        int nExcluded = set2.fillExcluded(values);
        for (int i = 0; i < nExcluded; i++) {
            set1.exclude(values[i]);
        }
        // Include in set2 all values included in set1
        int nIncluded = set1.fillIncluded(values);
        for (int i = 0; i < nIncluded; i++) {
            set2.include(values[i]);
        }
        if (set1.isFixed() || set2.isFixed()) {
            setActive(false);
        }
    }
}
