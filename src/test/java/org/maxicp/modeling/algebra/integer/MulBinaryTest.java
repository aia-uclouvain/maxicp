/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.algebra.integer;

import org.junit.jupiter.api.Test;
import org.maxicp.ModelDispatcher;
import org.maxicp.modeling.Factory;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MulBinaryTest {

    @Test
    public void symbolicMaxIncludesZeroWhenBCanBeFalse() {
        ModelDispatcher baseModel = Factory.makeModelDispatcher();
        IntExpression mul = new MulBinary(baseModel.intVar(-5, -3), baseModel.boolVar());
        assertEquals(-5, mul.min());
        assertEquals(0, mul.max());
    }
}
