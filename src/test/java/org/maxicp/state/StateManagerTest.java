/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.state;

import org.maxicp.state.copy.Copier;
import org.maxicp.state.trail.Trailer;
import java.util.stream.Stream;

public abstract class StateManagerTest {

    public static Stream<StateManager> getStateManager() {
        return Stream.of(new Trailer(), new Copier());
    }
}
