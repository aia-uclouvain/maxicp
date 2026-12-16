/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.util;

import org.junit.jupiter.api.Assumptions;
import org.maxicp.util.exception.NotImplementedException;

public class NotImplementedExceptionAssume {
    public static void fail(NotImplementedException e) {
        Assumptions.abort(e.getMessage());
    }
}
