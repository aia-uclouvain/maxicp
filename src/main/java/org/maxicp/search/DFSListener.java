/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.search;

import org.maxicp.state.StateManager;

public interface DFSListener {
    default void clear() {};
    default  void solution(int id, int pId) {};
    default void fail(int id, int pId) {};
    default void branch(int id, int pId) {};

    default void saveState(StateManager sm) {}
    default void restoreState(StateManager sm) {}
    default void branchingAction(Runnable action) {}

}