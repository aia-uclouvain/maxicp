/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.state;

import org.maxicp.state.copy.Copier;

/**
 * Object that can be saved by the {@link Copier}.
 */
public interface Storage {
    StateEntry save();
}
