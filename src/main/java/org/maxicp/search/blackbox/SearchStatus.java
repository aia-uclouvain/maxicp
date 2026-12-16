/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.search.blackbox;

public enum SearchStatus {
    PROVEN_OPTIMAL,
    IMPROVED,
    NOT_IMPROVED,
    UNSAT,
    SAT,
    UNKNOWN,
}