/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.setvar;

import org.maxicp.cp.engine.core.AbstractCPConstraint;
import org.maxicp.cp.engine.core.CPIntVar;
import org.maxicp.cp.engine.core.CPSetVar;
import org.maxicp.util.exception.InconsistencyException;

/**
 * Constraint that links the cardinality of a set variable to an integer variable.
 */
public class SetCard extends AbstractCPConstraint {

    CPSetVar set;
    CPIntVar card;

    /**
     * Creates a constraint that links a set variable to the cardinality of the set.
     * @param set  the set variable
     * @param card the integer variable representing the cardinality
     */
    public SetCard(CPSetVar set, CPIntVar card) {
        super(set.getSolver());
        this.set = set;
        this.card = card;
    }

    @Override
    public void post() {
        set.propagateOnDomainChange(this);
        card.propagateOnBoundChange(this);
        propagate();
    }

    @Override
    public void propagate() {
        card.removeBelow(set.nIncluded());
        card.removeAbove(set.nPossible() + set.nIncluded());

        if (card.min() > set.nIncluded() + set.nPossible()) throw new InconsistencyException();
        if (card.max() < set.nIncluded()) throw new InconsistencyException();
        if (card.min() == set.nIncluded() + set.nPossible()) {
            set.includeAll();
            card.removeAbove(card.min());
        } else if (card.max() == set.nIncluded()) {
            set.excludeAll();
            card.removeBelow(card.max());
        }
    }
}