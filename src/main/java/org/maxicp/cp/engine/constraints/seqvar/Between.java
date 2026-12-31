/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.seqvar;

import org.maxicp.cp.engine.core.AbstractCPConstraint;
import org.maxicp.cp.engine.core.CPSeqVar;

/**
 * Constraint enforcing that a node is required and appears strictly between two member nodes
 * ({@code prev ≺ node ≺ succ}) in a sequence variable ({@link CPSeqVar}).
 */
public class Between extends AbstractCPConstraint {

    private final CPSeqVar seqVar;
    private final int prev;
    private final int node;
    private final int succ;

    /**
     * Creates a constraint enforcing that {@code node} is required and appears strictly between
     * {@code prev} and {@code succ} in {@code seqVar}.
     *
     * @param seqVar the sequence variable
     * @param prev   the predecessor member node
     * @param node   the node required to appear between {@code prev} and {@code succ}
     * @param succ   the successor member node
     */
    public Between(CPSeqVar seqVar, int prev, int node, int succ) {
        super(seqVar.getSolver());
        this.seqVar = seqVar;
        this.prev = prev;
        this.node = node;
        this.succ = succ;
    }

    @Override
    public void post() {
        seqVar.between(prev, node, succ);
    }

}
