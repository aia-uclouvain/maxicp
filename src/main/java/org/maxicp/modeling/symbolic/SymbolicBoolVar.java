/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling.symbolic;

import org.maxicp.modeling.BoolVar;
import org.maxicp.modeling.algebra.bool.SymbolicBoolExpression;

public interface SymbolicBoolVar extends SymbolicIntVar, SymbolicBoolExpression, BoolVar {

}
