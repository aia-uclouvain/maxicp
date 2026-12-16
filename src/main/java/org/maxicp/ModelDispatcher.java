/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp;

import org.maxicp.cp.modeling.ModelProxyInstantiatorWithCP;
import org.maxicp.modeling.*;
import org.maxicp.modeling.algebra.Expression;
import org.maxicp.modeling.algebra.integer.IntExpression;
import org.maxicp.modeling.concrete.ConcreteModel;
import org.maxicp.modeling.symbolic.*;
import org.maxicp.search.BestFirstSearch;
import org.maxicp.search.ConcurrentDFSearch;
import org.maxicp.search.DFSearch;
import org.maxicp.search.SearchStatistics;
import org.maxicp.search.blackbox.BlackBoxSearch;
import org.maxicp.util.Ints;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.maxicp.Constants.HORIZON;

/**
 * A class that allows to create symbolic models
 */
public class ModelDispatcher implements ModelProxyInstantiator, AutoCloseable, ModelProxyInstantiatorWithCP, ModelProxy {
    private Model initialModel;
    private ThreadLocal<Model> currentModel;
    private final boolean rawSolver;
    private final List<IntVar> registeredIntVars = new ArrayList<>();
    private final List<IntervalVar> registeredIntervalVars = new ArrayList<>();

    /**
     * Creates a new {@code ModelDispatcher} backed by an empty symbolic model.
     */
    public ModelDispatcher() {
        this(false);
    }

    /**
     * Creates a new {@code ModelDispatcher}.
     *
     * @param rawSolver {@code true} if this dispatcher acts as a proxy for a raw {@code CPSolver}
     */
    public ModelDispatcher(boolean rawSolver) {
        this.rawSolver = rawSolver;
        initialModel = SymbolicModel.emptyModel(this);
        currentModel = new ThreadLocal<>();
        currentModel.set(initialModel);
    }

    /**
     * Returns whether this dispatcher is backed by a raw solver.
     *
     * @return {@code true} if backed by a raw solver, {@code false} otherwise
     */
    public boolean isRawSolver() {
        return rawSolver;
    }

    /**
     * Returns the current thread-local model, or the initial model if none is bound.
     *
     * @return the current model
     */
    public Model getModel() {
        Model m = currentModel != null ? currentModel.get() : null;
        return m != null ? m : initialModel;
    }

    /**
     * Sets the current model to {@code m}, which must originate from this dispatcher.
     *
     * @param <T> the concrete model subtype
     * @param m   the model to set as current
     * @return {@code m}
     */
    public <T extends Model> T setModel(T m) {
        if (m != null && !m.getModelProxy().equals(this))
            throw new RuntimeException("Model being assigned to this ModelProxy does not originate from here");
        currentModel.set(m);
        if (rawSolver && m != null) {
            initialModel = m;
        }
        return m;
    }

    /**
     * Shortcut for baseModel.getModel().getConstraints();
     * @return an iterable with all the constraints in the current model
     */
    public Iterable<Constraint> getConstraints() {
        return getModel().getConstraints();
    }

    /**
     * Infers the decision variables from the constraint graph of the current model.
     *
     * <p>A variable is considered a decision variable when it appears as an
     * "index / choice" argument in a constraint or expression that implements
     * {@link DecisionVarsProvider}.  Examples: the index variable of an
     * {@code Element1D/2D} expression, or any variable in the scope of an
     * {@code AllDifferent}, {@code Circuit}, {@code Table}, etc.</p>
     *
     * <p>Only leaf {@link IntVar} instances are returned – derived expressions
     * (sums, element results, views) are always excluded.</p>
     *
     * <p>The returned list is ordered by first-seen occurrence during a depth-first
     * walk of the constraint graph and contains no duplicates (identity-based).</p>
     *
     * @return unmodifiable list of candidate decision variables
     * @see DecisionVarCollector
     */
    public List<IntExpression> getDecisionVariables() {
        return DecisionVarCollector.collect(this);
    }

    /**
     * Infers the interval variables from the constraint graph and variable registrations of the current model.
     *
     * @return unmodifiable list of interval variables
     */
    public List<IntervalVar> getIntervalVariables() {
        return DecisionVarCollector.collectIntervals(this);
    }

    /**
     * Returns all non-constant {@link IntVar} instances created on this model dispatcher.
     *
     * @return unmodifiable list of registered integer variables
     */
    public List<IntVar> getRegisteredIntVars() {
        return Collections.unmodifiableList(registeredIntVars);
    }

    /**
     * Returns all {@link IntervalVar} instances created on this model dispatcher.
     *
     * @return unmodifiable list of registered interval variables
     */
    public List<IntervalVar> getRegisteredIntervalVars() {
        return Collections.unmodifiableList(registeredIntervalVars);
    }

    private <T extends IntVar> T registerIntVar(T v) {
        registeredIntVars.add(v);
        return v;
    }

    private <T extends IntervalVar> T registerIntervalVar(T v) {
        registeredIntervalVars.add(v);
        return v;
    }

    /**
     * Registers an integer variable created on a raw solver proxy.
     *
     * @param <T> the integer variable subtype
     * @param v   the variable to register
     * @return {@code v}
     */
    public <T extends IntVar> T registerRawIntVar(T v) {
        if (rawSolver) {
            registeredIntVars.add(v);
        }
        return v;
    }

    /**
     * Registers an interval variable created on a raw solver proxy.
     *
     * @param <T> the interval variable subtype
     * @param v   the interval variable to register
     * @return {@code v}
     */
    public <T extends IntervalVar> T registerRawIntervalVar(T v) {
        if (rawSolver) {
            registeredIntervalVars.add(v);
        }
        return v;
    }

    /**
     * Creates an array of {@code n} integer variables with domain {@code [0, domSize - 1]}.
     *
     * @param n       the number of variables to create
     * @param domSize the domain size (values {@code 0..domSize - 1})
     * @return an array of {@code n} integer variables
     */
    public IntVar[] intVarArray(int n, int domSize) {
        IntVar[] out = new IntVar[n];
        for (int i = 0; i < n; i++)
            out[i] = intVar(0, domSize - 1);
        if (n > 1) {
            addVariableGroup(Arrays.asList(out));
        }
        return out;
    }

    /**
     * Creates an array of {@code n} integer expressions using a generator function.
     *
     * @param n    the array length
     * @param body function mapping each index {@code 0..n - 1} to an integer expression
     * @return an array of {@code n} integer expressions
     */
    public IntExpression[] intVarArray(int n, Function<Integer, IntExpression> body) {
        IntExpression[] t = new IntExpression[n];
        for (int i = 0; i < n; i++)
            t[i] = body.apply(i);
        if (n > 1) {
            List<IntExpression> group = Arrays.stream(t).filter(Objects::nonNull).toList();
            if (group.size() > 1) {
                addVariableGroup(group);
            }
        }
        return t;
    }

    /**
     * Creates an integer variable with contiguous domain {@code [min, max]}.
     *
     * @param min the lower bound (inclusive)
     * @param max the upper bound (inclusive)
     * @return a new integer variable
     */
    public IntVar intVar(int min, int max) {
        return registerIntVar(new IntVarRangeImpl(this, min, max));
    }

    /**
     * Creates a named integer variable with contiguous domain {@code [min, max]}.
     *
     * @param id  the variable identifier
     * @param min the lower bound (inclusive)
     * @param max the upper bound (inclusive)
     * @return a new integer variable
     */
    public IntVar intVar(String id, int min, int max) {
        return registerIntVar(new IntVarRangeImpl(this, id, min, max));
    }

    /**
     * Creates an integer variable whose domain consists of the given values.
     *
     * @param values the allowed domain values
     * @return a new integer variable
     */
    public IntVar intVar(int[] values) {
        return registerIntVar(new IntVarSetImpl(this, Set.copyOf(Ints.asList(values))));
    }

    /**
     * Creates an integer variable whose domain consists of the given set of values.
     *
     * @param values the allowed domain values
     * @return a new integer variable
     */
    public IntVar intVar(Set<Integer> values) {
        return registerIntVar(new IntVarSetImpl(this, values));
    }

    /**
     * Creates a named integer variable whose domain consists of the given values.
     *
     * @param id     the variable identifier
     * @param values the allowed domain values
     * @return a new integer variable
     */
    public IntVar intVar(String id, int[] values) {
        return registerIntVar(new IntVarSetImpl(this, id, Set.copyOf(Ints.asList(values))));
    }

    /**
     * Creates a constant integer variable fixed to {@code value}.
     *
     * @param value the constant value
     * @return a fixed integer variable
     */
    public IntVar constant(int value) {
        return new IntVarRangeImpl(this, value, value);
    }

    /**
     * Creates an interval variable with explicit start, end, length bounds and presence flag.
     *
     * @param startMin  the earliest start time
     * @param startMax  the latest start time
     * @param endMin    the earliest end time
     * @param endMax    the latest end time
     * @param lengthMin the minimum length
     * @param lengthMax the maximum length
     * @param isPresent {@code true} if mandatory (present), {@code false} if optional
     * @return a new interval variable
     */
    public IntervalVar intervalVar(int startMin, int startMax, int endMin, int endMax, int lengthMin, int lengthMax, boolean isPresent) {
        return registerIntervalVar(new IntervalVarImpl(this, startMin, startMax, endMin, endMax, lengthMin, lengthMax, isPresent));
    }

    /**
     * Creates an interval variable within {@code [0, Constants.HORIZON]}.
     *
     * @param isPresent {@code true} if mandatory (present), {@code false} if optional
     * @return a new interval variable
     */
    public IntervalVar intervalVar(boolean isPresent) {
        return intervalVar(0, HORIZON,0, HORIZON, 0, HORIZON, isPresent);
    }

    /**
     * Creates an interval variable with fixed duration within {@code [0, Constants.HORIZON]}.
     *
     * @param duration  the fixed duration
     * @param isPresent {@code true} if mandatory (present), {@code false} if optional
     * @return a new interval variable
     */
    public IntervalVar intervalVar(int duration, boolean isPresent) {
        return intervalVar(0, HORIZON,0, HORIZON, duration, duration, isPresent);
    }

    /**
     * Creates an interval variable with time window {@code [startMin, endMax]} and fixed duration.
     *
     * @param startMin  the earliest start time
     * @param endMax    the latest end time
     * @param duration  the fixed duration
     * @param isPresent {@code true} if mandatory (present), {@code false} if optional
     * @return a new interval variable
     */
    public IntervalVar intervalVar(int startMin, int endMax, int duration, boolean isPresent) {
        return intervalVar(startMin, endMax - duration, startMin + duration, endMax, duration, duration, isPresent);
    }

    /**
     * Creates an array of {@code n} interval variables.
     *
     * @param n       the number of interval variables
     * @param present {@code true} if mandatory (present), {@code false} if optional
     * @return an array of {@code n} interval variables
     */
    public IntervalVar[] intervalVarArray(int n, boolean present) {
        IntervalVar[] out = new IntervalVar[n];
        for (int i = 0 ; i < n ; i++) {
            out[i] = intervalVar(present);
        }
        return out;
    }

    /**
     * Creates an array of {@code n} interval variables using a generator function.
     *
     * @param n    the number of interval variables
     * @param body function mapping each index {@code 0..n - 1} to an interval variable
     * @return an array of {@code n} interval variables
     */
    public IntervalVar[] intervalVarArray(int n, Function<Integer, IntervalVar> body) {
        IntervalVar[] out = new IntervalVar[n];
        for (int i = 0 ; i < n ; i++)
            out[i] = body.apply(i);
        return out;
    }

    /**
     * Creates an array of {@code n} boolean variables.
     *
     * @param n the number of boolean variables
     * @return an array of {@code n} boolean variables
     */
    public BoolVar[] boolVarArray(int n) {
        BoolVar[] out = new BoolVar[n];
        for (int i = 0; i < n; i++)
            out[i] = boolVar();
        if (n > 1) {
            addVariableGroup(Arrays.asList(out));
        }
        return out;
    }

    /**
     * Creates a new boolean variable.
     *
     * @return a new boolean variable
     */
    public BoolVar boolVar() {
        return registerIntVar(new BoolVarImpl(this));
    }

    /**
     * Creates a new sequence variable.
     *
     * @param nNode the total number of nodes
     * @param begin the start node index
     * @param end   the end node index
     * @return a new sequence variable
     */
    public SeqVar seqVar(int nNode, int begin, int end) {
        return new SeqVarImpl(this, nNode, begin, end);
    }

    @Override
    public void close() throws Exception {
        currentModel.remove();
        currentModel = null;
        initialModel = null;
    }

    /**
     * Declares a minimization objective on the given expression.
     *
     * @param v the expression to minimize
     * @return the symbolic minimization objective
     */
    public Objective minimize(Expression v) {
        return switch (getModel()) {
            case SymbolicModel sm -> sm.minimize(v);
            case ConcreteModel ignored -> throw new IllegalStateException("Cannot modify the optimisation method of an instantiated model");
            default -> throw new IllegalStateException("Unexpected value: " + getModel());
        };
    }

    /**
     * Declares a maximization objective on the given expression.
     *
     * @param v the expression to maximize
     * @return the symbolic maximization objective
     */
    public Objective maximize(Expression v) {
        return switch (getModel()) {
            case SymbolicModel sm -> sm.maximize(v);
            case ConcreteModel ignored -> throw new IllegalStateException("Cannot modify the optimisation method of an instantiated model");
            default -> throw new IllegalStateException("Unexpected value: " + getModel());
        };
    }

    /**
     * Creates a depth-first search with the given branching strategy.
     *
     * @param branching the branching supplier
     * @return a new {@link DFSearch} instance
     */
    public DFSearch dfSearch(Supplier<Runnable[]> branching) {
        return new DFSearch(this, branching);
    }

    /**
     * Creates a concurrent depth-first search with the given symbolic branching strategy.
     *
     * @param symbolicBranching the symbolic branching supplier
     * @return a new {@link ConcurrentDFSearch} instance
     */
    public ConcurrentDFSearch concurrentDFSearch(Supplier<SymbolicModel[]> symbolicBranching) {
        return new ConcurrentDFSearch(this, symbolicBranching);
    }

    /**
     * Creates a best-first search with the given branching strategy and node evaluator.
     *
     * @param <U>           the comparable evaluation type
     * @param branching     the branching supplier
     * @param nodeEvaluator the supplier computing each search node's priority
     * @return a new {@link BestFirstSearch} instance
     */
    public <U extends Comparable<U>> BestFirstSearch<U> bestFirstSearch(Supplier<Runnable[]> branching, Supplier<U> nodeEvaluator) {
        return new BestFirstSearch<U>(this, branching, nodeEvaluator);
    }

    /**
     * Creates a black-box search that automatically discovers the model's decision variables
     * (either {@link IntervalVar}s for scheduling models or {@link IntVar}s for combinatorial models).
     *
     * @return a configured {@link BlackBoxSearch} instance
     */
    public BlackBoxSearch blackBoxSearch() {
        return new BlackBoxSearch(this);
    }

    /**
     * Creates a black-box search over the specified integer decision variables.
     *
     * @param vars the integer decision variables
     * @return a configured {@link BlackBoxSearch} instance
     */
    public BlackBoxSearch blackBoxSearch(IntExpression... vars) {
        return new BlackBoxSearch(this, vars);
    }

    /**
     * Creates a black-box search over the specified interval variables.
     *
     * @param intervals the interval decision variables
     * @return a configured {@link BlackBoxSearch} instance
     */
    public BlackBoxSearch blackBoxSearch(IntervalVar... intervals) {
        return new BlackBoxSearch(this, intervals);
    }

    /**
     * Creates a black-box search over the specified 2D matrix of interval variables.
     *
     * @param intervals the 2D array of interval decision variables
     * @return a configured {@link BlackBoxSearch} instance
     */
    public BlackBoxSearch blackBoxSearch(IntervalVar[][] intervals) {
        return new BlackBoxSearch(this, intervals);
    }

    /**
     * Instantiates the model and solves it using black-box search.
     *
     * @return the search statistics
     */
    public SearchStatistics solve() {
        return runCP(() -> blackBoxSearch().solve());
    }

    /**
     * Instantiates the model and solves it using black-box search within the given time limit (in seconds).
     *
     * @param timeLimitInSeconds the time limit in seconds
     * @return the search statistics
     */
    public SearchStatistics solve(int timeLimitInSeconds) {
        return runCP(() -> blackBoxSearch().solve(timeLimitInSeconds));
    }

    /**
     * Instantiates the model and solves it using black-box search with a stopping predicate.
     *
     * @param limit predicate evaluated during search that stops the search when returning {@code true}
     * @return the search statistics
     */
    public SearchStatistics solve(Predicate<SearchStatistics> limit) {
        return runCP(() -> blackBoxSearch().solve(limit));
    }

    /**
     * Instantiates the model and optimizes the given objective using black-box search.
     *
     * @param objective the objective to optimize
     * @return the search statistics
     */
    public SearchStatistics optimize(Objective objective) {
        return runCP(() -> blackBoxSearch().optimize(objective));
    }

    /**
     * Instantiates the model and optimizes the given objective using black-box search within the given time limit (in seconds).
     *
     * @param objective          the objective to optimize
     * @param timeLimitInSeconds the time limit in seconds
     * @return the search statistics
     */
    public SearchStatistics optimize(Objective objective, int timeLimitInSeconds) {
        return runCP(() -> blackBoxSearch().optimize(objective, timeLimitInSeconds));
    }

    /**
     * Instantiates the model and optimizes the given objective using black-box search with a stopping predicate.
     *
     * @param objective the objective to optimize
     * @param limit     predicate evaluated during search that stops the search when returning {@code true}
     * @return the search statistics
     */
    public SearchStatistics optimize(Objective objective, Predicate<SearchStatistics> limit) {
        return runCP(() -> blackBoxSearch().optimize(objective, limit));
    }

    /**
     * Records a logical group of variables (such as an array) to guide structure-aware search heuristics.
     *
     * @param group the list of related integer expressions
     */
    public void addVariableGroup(List<IntExpression> group) {
        if (getModel() instanceof SymbolicModel sm) {
            setModel(sm.addVariableGroup(group));
        } else if (getModel() instanceof ConcreteModel cm && cm.symbolicCopy() != null) {
            cm.symbolicCopy().addVariableGroup(group);
        }
    }
}
