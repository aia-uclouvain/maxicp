/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.symbolic;

import org.maxicp.modeling.IntVar;
import org.maxicp.modeling.algebra.integer.SymbolicIntExpression;

public interface SymbolicIntVar extends IntVar, SymbolicIntExpression, SymbolicVar {

}
