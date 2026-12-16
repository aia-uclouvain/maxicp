/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.modeling;

import org.junit.jupiter.api.Test;
import org.maxicp.ModelDispatcher;
import org.maxicp.cp.engine.core.AbstractCPConstraint;
import org.maxicp.cp.engine.core.CPConstraint;
import org.maxicp.modeling.BoolVar;
import org.maxicp.modeling.Factory;
import org.maxicp.modeling.CustomConstraint;
import org.maxicp.modeling.IntVar;
import org.maxicp.modeling.Model;
import org.maxicp.modeling.concrete.ConcreteModel;
import org.maxicp.modeling.concrete.ConcreteModelTest;
import org.maxicp.search.DFSearch;
import org.maxicp.search.SearchStatistics;
import org.maxicp.search.Searches;
import org.maxicp.state.StateManager;
import org.maxicp.util.exception.InconsistencyException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ConcreteCPModelTest extends ConcreteModelTest<ConcreteCPModel, CPConstraint> {

    @Override
    public ConcreteCPModel modelSupplier(StateManager stateManager) {
        Model model = Factory.makeModelDispatcher().getModel();
        ConcreteCPModel concreteCPModel = new CPModelInstantiator.Instantiator(() -> stateManager).instantiate(model);
        return concreteCPModel;
    }

    @Override
    public CustomConstraint<ConcreteCPModel, CPConstraint> mockConstraint() {
        return new MockConstraint() {
            @Override
            public CPConstraint instantiate(ConcreteCPModel concreteModel) {
                return new AbstractCPConstraint(concreteModel.solver) {
                };
            }
        };
    }

    @Test
    public void testFixPointIsReenabledAfterAFailedAddWithoutFixPoint() throws Exception {
        try (ModelDispatcher md = Factory.makeModelDispatcher()) {
            IntVar a = md.intVar(0, 10);
            IntVar b = md.intVar(0, 10);
            ConcreteModel cm = md.cpInstantiate();
            cm.getStateManager().saveState();
            assertThrows(InconsistencyException.class, () -> md.add(Factory.eq(a, 42), false));
            cm.getStateManager().restoreState();
            md.add(Factory.le(Factory.plus(a, b), 3));
            assertEquals(3, a.max());
            assertEquals(3, b.max());
        }
    }

    @Test
    public void testSymbolicBoolVarFirstInstantiatedInConcreteMode() throws Exception {
        try (ModelDispatcher md = Factory.makeModelDispatcher()) {
            IntVar x = md.intVar(-2, 2);
            BoolVar b = md.boolVar();
            md.runCP(cp -> {
                // b is instantiated for the first time here, while the model is already concrete
                md.add(Factory.neq(Factory.mul(x, b), -2));
                DFSearch dfs = cp.dfSearch(Searches.firstFailBinary(x, b));
                SearchStatistics stats = dfs.solve();
                assertEquals(9, stats.numberOfSolutions());
            });
        }
    }
}
