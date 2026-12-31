/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.constraints.seqvar;

import org.maxicp.modeling.SeqVar;
import org.maxicp.modeling.constraints.helpers.ConstraintFromRecord;

/**
 * Constraint enforcing that {@code node} is required and appears strictly between {@code prev} and {@code after}
 * in a sequence variable ({@link SeqVar}).
 *
 * @param seqVar the sequence variable
 * @param prev   the predecessor member node
 * @param node   the node required to appear between {@code prev} and {@code after}
 * @param after  the successor member node
 */
public record Between(SeqVar seqVar, int prev, int node, int after) implements ConstraintFromRecord {
}
