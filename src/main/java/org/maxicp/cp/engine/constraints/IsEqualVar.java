/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints;

import org.maxicp.cp.CPFactory;
import org.maxicp.cp.engine.core.AbstractCPConstraint;
import org.maxicp.cp.engine.core.CPBoolVar;
import org.maxicp.cp.engine.core.CPConstraint;
import org.maxicp.cp.engine.core.CPIntVar;


/**
 * Reified equality constraint
 * @see CPFactory#isEq(CPIntVar, CPIntVar)
 */
public class IsEqualVar extends AbstractCPConstraint { // b <=> x == y

    private final CPBoolVar b;
    private final CPIntVar x;
    private final CPIntVar y;
    private final CPConstraint isEq;
    private final CPConstraint isNotEq;

    /**
     * Returns a boolean variable representing
     * whether two variables are equal
     * @param b the boolean variable that is set to true
     *          if and only if x == y
     * @param x first variable
     * @param y second variable
     */
    public IsEqualVar(CPBoolVar b, CPIntVar x, CPIntVar y) {
        super(b.getSolver());
        this.b = b;
        this.x = x;
        this.y = y;
        isEq = CPFactory.eq(x, y);
        isNotEq = CPFactory.neq(x, y);
    }

    @Override
    public void post() {
        propagate();
        if (isActive()) {
            x.propagateOnDomainChange(this);
            y.propagateOnDomainChange(this);
            b.propagateOnFix(this);
        }
    }

    @Override
    public void propagate() {
        if (b.isTrue()) {
            setActive(false); //needs to be first to avoid infinite loop
            this.getSolver().post(isEq, false);
        } else if (b.isFalse()) {
            setActive(false);
            this.getSolver().post(isNotEq, false);
        } else if (x.min() > y.max() || x.max() < y.min()) {
            setActive(false);
            b.fix(false);
        } else if (x.isFixed()) {
            if (y.isFixed()) {
                setActive(false);
                b.fix(true); //always true due to the condition above
            } else if (!y.contains(x.min())) {
                setActive(false);
                b.fix(false);
            }
        } else if (y.isFixed() && !x.contains(y.min())) {
            setActive(false);
            b.fix(false);
        }
    }
}
