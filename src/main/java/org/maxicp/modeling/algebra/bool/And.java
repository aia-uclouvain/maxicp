/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.algebra.bool;

import org.maxicp.modeling.algebra.Expression;
import org.maxicp.modeling.algebra.NonLeafExpressionNode;
import org.maxicp.modeling.algebra.VariableNotFixedException;
import org.maxicp.modeling.algebra.integer.IntExpression;
import org.maxicp.util.ImmutableSet;

import java.util.Collection;
import java.util.function.Function;

public record And(ImmutableSet<BoolExpression> exprs) implements SymbolicBoolExpression, NonLeafExpressionNode {

    public And(BoolExpression[] exprs) {
        this(ImmutableSet.of(exprs));
    }

    @Override
    public Collection<? extends Expression> computeSubexpressions() {
        return exprs;
    }

    @Override
    public boolean defaultEvaluateBool() throws VariableNotFixedException {
        boolean atLeastOneNotFixed = false;
        for (BoolExpression b : exprs) {
            if (!b.isFixed()) {
                atLeastOneNotFixed = true;
            } else if (!b.evaluateBool()) {
                return false;
            }
        }
        if (atLeastOneNotFixed)
            throw new VariableNotFixedException();
        return true;
    }

    @Override
    public boolean isFixed() {
        boolean atLeastOneUnfixed = false;
        for (BoolExpression b : exprs) {
            if (b.isFixed() && b.max() == 0)
                return true;
            if (!b.isFixed())
                atLeastOneUnfixed = true;
        }
        return !atLeastOneUnfixed;
    }

    @Override
    public IntExpression mapSubexpressions(Function<Expression, Expression> f) {
        return new And(exprs.stream().map(x -> (BoolExpression) f.apply(x)).collect(ImmutableSet.toImmutableSet()));
    }

    @Override
    public String toString() {
        return show();
    }
}
