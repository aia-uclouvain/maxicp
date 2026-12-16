/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.constraints;

import org.maxicp.modeling.algebra.bool.BoolExpression;
import org.maxicp.modeling.constraints.helpers.ConstraintFromRecord;

/**
 * Constraint enforcing that a boolean expression {@code expr} evaluates to {@code true} (1).
 *
 * @param expr the boolean expression that must hold true
 */
public record ExpressionIsTrue(BoolExpression expr) implements ConstraintFromRecord {}
