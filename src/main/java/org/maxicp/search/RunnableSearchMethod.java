/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.search;

import org.maxicp.state.StateManager;

import java.util.function.Supplier;

public abstract class RunnableSearchMethod extends AbstractSearchMethod<Runnable> {
    public RunnableSearchMethod(StateManager sm, Supplier<Runnable[]> branching) {
        super(sm, branching);
    }
}
