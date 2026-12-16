/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.constraints.scheduling;

import org.maxicp.modeling.IntervalVar;
import org.maxicp.modeling.constraints.helpers.ConstraintFromRecord;

/**
 * Disjunctive scheduling constraint ensuring that no two present intervals in {@code intervals} overlap in time.
 *
 * @param intervals the interval variables that must not overlap
 */
public record NoOverlap(IntervalVar... intervals) implements ConstraintFromRecord {
}
