/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.modeling;

import org.maxicp.modeling.algebra.integer.IntExpression;
import org.maxicp.modeling.symbolic.SymbolicModel;
import java.util.List;

public interface Model {

    SymbolicModel symbolicCopy();

    Iterable<Constraint> getConstraints();

    ModelProxy getModelProxy();

    default List<List<IntExpression>> getVariableGroups() {
        SymbolicModel sym = symbolicCopy();
        return sym != null && sym != this ? sym.getVariableGroups() : List.of();
    }
}
