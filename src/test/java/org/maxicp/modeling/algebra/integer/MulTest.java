/*
 * MaxiCP is under MIT License
 * Copyright (c)  2026 UCLouvain
 */

package org.maxicp.modeling.algebra.integer;

import org.junit.jupiter.api.Test;
import org.maxicp.ModelDispatcher;
import org.maxicp.modeling.Factory;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MulTest {

    @Test
    public void symbolicBoundsOfProduct() {
        ModelDispatcher baseModel = Factory.makeModelDispatcher();
        IntExpression mul = new Mul(baseModel.intVar(1, 3), baseModel.intVar(-2, 4));
        assertEquals(-6, mul.min());
        assertEquals(12, mul.max());
    }
}
