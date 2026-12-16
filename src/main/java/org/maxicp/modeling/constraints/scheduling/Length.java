/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.constraints.scheduling;

import org.maxicp.modeling.IntervalVar;
import org.maxicp.modeling.constraints.helpers.ConstraintFromRecord;

/**
 * Constraint fixing the length of an interval variable to a given constant value.
 *
 * @param interval the interval variable
 * @param length   the required length of the interval when present
 */
public record Length(IntervalVar interval, int length) implements ConstraintFromRecord {

}
