/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.algebra.integer;

import org.maxicp.modeling.algebra.Expression;
import org.maxicp.modeling.algebra.NonLeafExpressionNode;
import org.maxicp.modeling.algebra.VariableNotFixedException;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;

public record CstOffset(IntExpression expr, int v) implements SymbolicIntExpression, NonLeafExpressionNode {
    @Override
    public Collection<Expression> computeSubexpressions() {
        return List.of(expr);
    }

    @Override
    public CstOffset mapSubexpressions(Function<Expression, Expression> f) {
        return new CstOffset((IntExpression) f.apply(expr), v);
    }

    @Override
    public int defaultEvaluate() throws VariableNotFixedException {
        return expr().evaluate() + v;
    }

    @Override
    public int defaultMin() {
        return expr().min() + v;
    }

    @Override
    public int defaultMax() {
        return expr().max() + v;
    }

    @Override
    public boolean defaultContains(int val) {
        return expr.contains(val - v);
    }

    @Override
    public int defaultFillArray(int[] array) {
        int size = expr.fillArray(array);
        for (int i = 0; i < size; i++)
            array[i] = array[i] + this.v;
        return size;
    }

    @Override
    public int defaultSize() {
        return expr.size();
    }

    @Override
    public String toString() {
        return show();
    }
}
