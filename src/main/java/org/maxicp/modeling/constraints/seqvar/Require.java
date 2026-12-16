/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.constraints.seqvar;

import org.maxicp.modeling.SeqVar;
import org.maxicp.modeling.constraints.helpers.ConstraintFromRecord;

/**
 * Require a node to be visited within a {@link SeqVar}
 * @param seqVar sequence where a particular node must be visited
 * @param node node that must be visited
 */
public record Require(SeqVar seqVar, int node) implements ConstraintFromRecord {}
