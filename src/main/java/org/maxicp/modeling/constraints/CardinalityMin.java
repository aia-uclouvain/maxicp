/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.constraints;

import org.maxicp.modeling.DecisionVarsProvider;
import org.maxicp.modeling.IntVar;
import org.maxicp.modeling.algebra.integer.IntExpression;
import org.maxicp.modeling.constraints.helpers.CacheScope;
import org.maxicp.modeling.constraints.helpers.ConstraintFromRecord;

import java.util.Arrays;
import java.util.Collection;
import java.util.Optional;

/**
 * Lower-bound cardinality constraint ensuring that each value {@code v} in {@code 0..array.length - 1}
 * appears at least {@code array[v]} times in {@code x}.
 *
 * @param x     the array of integer expressions
 * @param array the minimum number of occurrences for each value {@code 0..array.length - 1}
 */
public record CardinalityMin(IntExpression[] x, int[] array) implements ConstraintFromRecord, CacheScope, DecisionVarsProvider {

    @Override
    public Collection<IntExpression> decisionVariables() {
        return Arrays.stream(x).filter(IntVar.class::isInstance).toList();
    }
}
