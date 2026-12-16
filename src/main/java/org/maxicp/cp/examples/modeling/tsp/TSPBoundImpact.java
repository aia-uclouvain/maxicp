/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.examples.modeling.tsp;

import org.maxicp.ModelDispatcher;
import org.maxicp.cp.examples.utils.TSPInstance;
import org.maxicp.modeling.Factory;
import org.maxicp.modeling.IntVar;
import org.maxicp.modeling.algebra.bool.Eq;
import org.maxicp.modeling.algebra.bool.NotEq;
import org.maxicp.modeling.algebra.integer.IntExpression;
import org.maxicp.modeling.symbolic.Objective;
import org.maxicp.search.DFSearch;
import org.maxicp.search.SearchStatistics;
import org.maxicp.util.io.InputReader;

import java.util.function.Function;
import java.util.stream.IntStream;

import static org.maxicp.modeling.Factory.*;
import static org.maxicp.search.Searches.*;

/**
 * The Traveling Salesman Problem (TSP) solved with Bound-Impact Value Selection (BIVS).
 *
 * <p>Given a set of cities and the pairwise travel distances between them, find the shortest
 * Hamiltonian cycle visiting every city exactly once and returning to the starting city.
 * Modeled with successor variables and a {@code circuit} constraint, and solved with a
 * minimum-domain variable selector paired with a bound-impact value selector on total distance.
 * See <a href="https://en.wikipedia.org/wiki/Travelling_salesman_problem">Wikipedia</a>.
 */
public class TSPBoundImpact {

    public static void main(String[] args) {

        TSPInstance instance = new TSPInstance("data/TSP/gr21.xml");
        int n = instance.n;
        int[][] distanceMatrix = instance.distanceMatrix;

        // create a model of the problem
        ModelDispatcher baseModel = Factory.makeModelDispatcher();
        // successor of each city in a TSP tour
        IntVar[] successor = baseModel.intVarArray(n, n);
        // distance between a city and its successor
        IntExpression[] distToSuccessor = IntStream.range(0, n)
                .mapToObj(city -> get(distanceMatrix[city], successor[city]))
                .toArray(IntExpression[]::new);
        // the successors must define a circuit between all cities
        baseModel.add(circuit(successor));
        // objective is the sum of distances
        IntExpression totalDist = sum(distToSuccessor);
        // objective needs to be minimized
        Objective minimizeDistance = minimize(totalDist);

        // run with a search procedure
        baseModel.runCP((cp) -> {
            DFSearch search = cp.dfSearch(heuristicBinary(
                    minDomVariableSelector(successor), // min dom variable heuristic
                    boundImpactValueSelector(totalDist))); // bound impact value heuristic

            // print each solution found
            search.onSolution(() -> {
                System.out.println(totalDist);
            });
            SearchStatistics statistics = search.optimize(minimizeDistance); // actually solve the problem
            System.out.println(statistics);
        });

    }

}
