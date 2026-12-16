/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.constraints.scheduling;

import org.maxicp.modeling.IntervalVar;
import org.maxicp.modeling.constraints.helpers.ConstraintFromRecord;

/**
 * Constraint fixing the start time of an interval variable to a given constant value.
 *
 * @param intervalVar the interval variable
 * @param start       the fixed start time
 */
public record Start(IntervalVar intervalVar, int start) implements ConstraintFromRecord {

}