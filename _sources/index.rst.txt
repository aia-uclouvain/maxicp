.. highlight:: java
   :linenothreshold: 4


########################################################################################
MaxiCP: A Not So Mini Constraint Programming Solver
########################################################################################

.. raw:: html

   <div class="hero-card">
     <p class="hero-lead">
       <strong>MaxiCP</strong> is an open-source, MIT-licensed Java Constraint Programming (CP)
       solver designed for combinatorial optimization, scheduling, and vehicle routing.
       Built on the clean architecture of MiniCP, it combines educational clarity with
       research-grade propagation, sequence and interval variables, symbolic modeling, and
       out-of-the-box black-box search.
     </p>
     <div class="hero-badges">
       <span class="hero-badge accent">Maven Central v1.0.1</span>
       <span class="hero-badge">MIT License</span>
       <span class="hero-badge">Java 21+</span>
       <span class="hero-badge">Scheduling &amp; Routing</span>
       <span class="hero-badge">XCSP3 Ready</span>
     </div>
     <div class="hero-actions">
       <a class="hero-btn hero-btn-primary" href="learning_maxicp/getting_started.html">Get Started &rarr;</a>
       <a class="hero-btn hero-btn-secondary" href="intro.html#install">Install via Maven</a>
       <a class="hero-btn hero-btn-secondary" href="https://aia-uclouvain.github.io/maxicp/tech-report/maxicp.pdf">Tech Report (PDF)</a>
       <a class="hero-btn hero-btn-secondary" href="https://javadoc.io/doc/org.maxicp/maxicp/latest/org.maxicp/module-summary.html">Javadoc</a>
       <a class="hero-btn hero-btn-secondary" href="https://github.com/aia-uclouvain/maxicp">GitHub</a>
     </div>
   </div>


What is MaxiCP?
===============

MaxiCP is a trail-based Constraint Programming solver written in Java (21+) at UCLouvain
and evolved from `MiniCP <http://www.minicp.org>`_. While staying readable and extensible
for teaching and algorithm research, MaxiCP provides the modeling abstractions and
filtering algorithms needed to tackle challenging scheduling, routing, and combinatorial
problems.

A defining characteristic of MaxiCP is its **dual-layer API**:

- The **Symbolic Modeling API** (``ModelDispatcher``) treats models as immutable,
  first-class objects — enabling concise algebraic expressions, model transformations,
  Embarrassingly Parallel Search (EPS), and XCSP3 solving.
- The **Raw CP Engine API** (``CPSolver``) exposes concrete variables, delta-based
  propagators, and trail-based state management directly for custom global constraints
  and fine-grained search engineering.


Key Features
============

.. raw:: html

   <div class="feature-grid">
     <div class="feature-card">
       <h3>Symbolic &amp; Raw APIs</h3>
       <p>Write concise immutable models with <code>ModelDispatcher</code> or drop down to <code>CPSolver</code> for custom propagators and delta-driven filtering.</p>
       <a class="feature-link" href="learning_maxicp/symbolic_modeling.html">Explore Symbolic Modeling &rarr;</a>
     </div>
     <div class="feature-card">
       <h3>Scheduling &amp; Cumulative Functions</h3>
       <p>Model optional tasks, alternative resources, and reservoirs with conditional <code>IntervalVar</code>s and compositional <code>pulse</code> / <code>step</code> cumulative expressions.</p>
       <a class="feature-link" href="learning_maxicp/scheduling.html">Explore Scheduling &rarr;</a>
     </div>
     <div class="feature-card">
       <h3>Sequence Variables for Routing</h3>
       <p>First-class <code>SeqVar</code> domain with optional visits, transition times, cumulative loads, and insertion-based LNS for TSP, CVRPTW, PDP, and DARP.</p>
       <a class="feature-link" href="learning_maxicp/seqvar.html">Explore Sequence Variables &rarr;</a>
     </div>
     <div class="feature-card">
       <h3>Black-Box &amp; Custom Search</h3>
       <p>Use drop-in multi-phase <code>BlackBoxSearch</code> (restarts, conflict-driven branching, FDS, LNS) or compose custom heuristics, VOLNS, and parallel EPS.</p>
       <a class="feature-link" href="learning_maxicp/search_strategies.html">Explore Search &rarr;</a>
     </div>
     <div class="feature-card">
       <h3>Rich Global Constraints</h3>
       <p><code>AllDifferent</code> (DC/FWC), <code>TableCT</code> / <code>ShortTableCT</code>, <code>Circuit</code>, <code>BinPacking</code>, <code>CostGCC</code>, <code>NoOverlap</code>, <code>LexLe</code>, and more.</p>
       <a class="feature-link" href="learning_maxicp/propagation.html">Explore Propagation &amp; Constraints &rarr;</a>
     </div>
     <div class="feature-card">
       <h3>XCSP3 Solver &amp; CLI</h3>
       <p>Load and solve standard XCSP3 <code>.xml</code> and <code>.xml.lzma</code> CSP/COP benchmarks directly from Java or via the standalone competition CLI.</p>
       <a class="feature-link" href="learning_maxicp/xcsp3.html">Explore XCSP3 Support &rarr;</a>
     </div>
   </div>


Quick Examples
==============

Example 1: Combinatorial Modeling (N-Queens)
---------------------------------------------

Place *n* queens on an *n × n* chessboard so that no two queens share a row, column, or
diagonal. With the symbolic modeling API, variables, diagonal expressions, global
constraints, and search take only a few lines:

.. code-block:: java

    import org.maxicp.ModelDispatcher;
    import org.maxicp.modeling.IntVar;
    import org.maxicp.modeling.algebra.integer.IntExpression;
    import org.maxicp.search.DFSearch;
    import org.maxicp.search.SearchStatistics;

    import java.util.Arrays;

    import static org.maxicp.modeling.Factory.*;
    import static org.maxicp.search.Searches.firstFailBinary;

    int n = 12;
    ModelDispatcher model = makeModelDispatcher();

    IntVar[] q = model.intVarArray(n, n);
    IntExpression[] qL = model.intVarArray(n, i -> q[i].plus(i));
    IntExpression[] qR = model.intVarArray(n, i -> q[i].minus(i));

    model.add(allDifferent(q));
    model.add(allDifferent(qL));
    model.add(allDifferent(qR));

    model.runCP(cp -> {
        DFSearch dfs = cp.dfSearch(firstFailBinary(q));
        dfs.onSolution(() -> System.out.println(Arrays.toString(q)));
        SearchStatistics stats = dfs.solve(s -> s.numberOfSolutions() >= 1);
        System.out.println(stats);
    });

See :ref:`getting_started` for a complete line-by-line walkthrough comparing both the raw
and modeling APIs.


Example 2: Scheduling with Cumulative Functions and Black-Box Search (RCPSP)
-----------------------------------------------------------------------------

Schedule a set of activities with fixed durations, precedence relations, and shared
renewable resources of limited capacity while minimizing the project makespan. MaxiCP's
cumulative functions and built-in ``BlackBoxSearch`` make scheduling models concise and
fast out of the box:

.. code-block:: java

    import org.maxicp.ModelDispatcher;
    import org.maxicp.modeling.IntervalVar;
    import org.maxicp.modeling.algebra.integer.IntExpression;
    import org.maxicp.modeling.algebra.scheduling.CumulFunction;
    import org.maxicp.modeling.symbolic.Objective;
    import org.maxicp.search.SearchMethod;

    import java.util.Arrays;

    import static org.maxicp.modeling.Factory.*;

    ModelDispatcher model = makeModelDispatcher();
    IntervalVar[] tasks = model.intervalVarArray(nActivities, true);
    for (int i = 0; i < nActivities; i++) {
        model.add(length(tasks[i], duration[i]));
    }

    // Build compositional cumulative resource profiles
    for (int r = 0; r < nResources; r++) {
        CumulFunction resource = flat();
        for (int i = 0; i < nActivities; i++) {
            if (consumption[r][i] > 0) {
                resource = sum(resource, pulse(tasks[i], consumption[r][i]));
            }
        }
        model.add(le(resource, capa[r]));
    }

    // Precedence constraints
    for (int i = 0; i < nActivities; i++) {
        for (int k : successors[i]) {
            model.add(endBeforeStart(tasks[i], tasks[k]));
        }
    }

    IntExpression makespan = max(Arrays.stream(tasks)
            .map(t -> endOr(t, 0)).toArray(IntExpression[]::new));
    Objective obj = minimize(makespan);

    model.runCP(cp -> {
        SearchMethod search = cp.blackBoxSearch();
        search.onSolution(() -> System.out.println("makespan: " + makespan));
        search.optimize(obj);
    });

See :ref:`scheduling` (including an interactive cumulative-function playground) and
:ref:`allmodels` for 59 runnable examples across scheduling, routing, and puzzles.


Quick Start with Maven
======================

Add MaxiCP directly from `Maven Central <https://central.sonatype.com/artifact/org.maxicp/maxicp>`_
to your ``pom.xml``:

.. code-block:: xml

    <dependency>
        <groupId>org.maxicp</groupId>
        <artifactId>maxicp</artifactId>
        <version>1.0.1</version>
    </dependency>

See :ref:`intro` for Javadoc links and building from source.


Citing MaxiCP
=============

If you use MaxiCP in your research or teaching, please cite it using the following
LaTeX BibTeX entry:

.. code-block:: bibtex

    @misc{maxicp,
      title        = {{MaxiCP: A Not So Mini Constraint Programming Solver}},
      author       = {Pierre Schaus and Guillaume Derval and Augustin Delecluse and Laurent Michel and Pascal Van Hentenryck},
      year         = {2026},
      howpublished = {\url{https://www.maxicp.org/}},
    }

A detailed presentation of MaxiCP's architecture and algorithms is also available in the
`MaxiCP Technical Report (PDF) <https://aia-uclouvain.github.io/maxicp/tech-report/maxicp.pdf>`_.


User Guide
==========

.. toctree::
   :maxdepth: 1

   intro
   learning_maxicp/getting_started
   learning_maxicp/architecture
   learning_maxicp/state_management
   learning_maxicp/propagation
   learning_maxicp/search_strategies
   learning_maxicp/scheduling
   learning_maxicp/seqvar
   learning_maxicp/symbolic_modeling
   learning_maxicp/xcsp3
   learning_maxicp/allmodels
   references
