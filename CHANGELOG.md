# Changelog

All notable changes to MaxiCP are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.1] - 2026-12-16

### Highlights
- **Hardened core constraints & modeling layer**: over 40 targeted bug fixes across arithmetic, global constraints, scheduling, sequence variables, symbolic algebra, and state management.
- **Major test coverage expansion**: increased instruction coverage from **75.86% to 88.50%** (branch coverage from **68.49% to 79.73%**; XCSP3 coverage from **36.3% to 79.9%**), with 2,503 passing unit tests.
- **Cleaner API documentation & licensing**: standardized MIT license and author headers across all source and test files, resolved all Javadoc HTML/doclint warnings across the 18 main public API classes, enabled `-Xdoclint:syntax,reference,html` in `pom.xml`, and added clear problem descriptions to all 59 raw and modeling examples.

### Bug Fixes
- **Core constraints & propagation**:
  - Clear the propagation queue on failure during `post` (#26) and restore `disableFixPoint` on instantiation failure (#27).
  - Fix `Sum` partial-sum integer overflow (#60), `MulVar` division-by-zero (#61), `Square` bounds/overflow/post-fixpoint (#36), `Element1DVar` aliased bounds (#62), `Element1DDC` support counters with holes (#64), `InversePerm` deltas and out-of-range domains (#65), `AtLeastNValueFWC` lower bound (#37), `CardinalityMinFWC` post-fixpoint early exit (#39), `NegTableCT` domain-size product overflow (#38), `Table` repeated variables (#53), `IsOr` initial propagation (#29), and trivially true/false reified `InSet` (#28).
- **Scheduling & sequence variables**:
  - Fix `NoOverlap` on absent/late optional intervals, `NoOverlapWithPosition` transition bounds (#41), `GeneralizedCumulativeConstraint` initial timeline bounds (#43), `AlwaysIn` immutable activity list (#67), `TransitionTimes` (#42) and `Distance` (#66) listener registration order, and `CPSeqVar` invalid insert failure handling (#52).
  - Align `startAfter` (`start >= v`, #31) and symbolic `endBefore` (`end <= v`, #59) semantics everywhere; fix `StackOverflowError` in `isFixed()` on symbolic scheduling boolean expressions.
- **Symbolic modeling, search & state**:
  - Keep repeated expressions in modeling `AllDifferent` (#32); fix `Sorted` instantiation (#30), symbolic `Mul`/`MulBinary` bounds (#33, #34), `BoolVar` concrete `contains` (#63), `Abs.defaultContains`, `And` short-circuiting, `ConcreteCPModel` nested `And(Eq)` and view instantiation, `CPSetVarImpl.isFixed` (#35), `StateRef` (#24), `BestFirstSearch` objective bound re-application (#44), `BlackBoxSearch` proof soundness with `SetTimes` (#45, #47), `CopyMap(Map)`, `Arrays`, and `DistanceMatrix` symmetry (#57).
  - Speed up `jumpTo` via reference-based comparison (#15).
- **XCSP3**:
  - Fix `binPacking` 0-based indexing and used-bins condition (#50, #51), two-list `channel` start indices (#49), `circuit` self-loops (#48), negative all-star conflict tuples (#54), negative variable exponents in `pow` (#55), and clean `s UNSUPPORTED` status reporting (#56).

### API & Dependency Changes
- Renamed `Searches.branchOnStatusThenStarts` to `Searches.branchOnIntervals` and extended it to also branch on interval length (#46).
- Upgraded `org.json:json` to `20260719`.

### Documentation & Examples
- Updated the user guide (`allmodels.rst` now lists all 59 examples, Java 21+ requirements, `BlackBoxSearch`, `branchOnIntervals`, fixed links and snippets) and the technical report (`tech-report/maxicp.tex`).
- Fixed DARP modeling capacity scaling (#58).

## [1.0.0] - 2026-10-31

### Highlights
- First stable release of **MaxiCP** on Maven Central (`org.maxicp:maxicp:1.0.0`), targeting Java 21+.
- Dual-layer architecture combining the raw CP engine (`CPSolver`, `CPFactory`) and the immutable symbolic modeling layer (`ModelDispatcher`, `Factory`) with Embarrassingly Parallel Search (EPS).
- Full scheduling support with conditional time-interval variables (`CPIntervalVar` / `IntervalVar`) and compositional cumulative functions (`pulse`, `stepAtStart`, `stepAtEnd`, `alwaysIn`) compiled to Generalized Cumulative.
- Sequence variables (`CPSeqVar` / `SeqVar`) with optional visits, transition times, cumulative capacity, distance, and `RelaxedSequence` LNS for routing problems.
- Built-in multi-phase `BlackBoxSearch` for both combinatorial (`IntVar`) and scheduling (`IntervalVar`) models.
- Built-in XCSP3 parser, Java API (`XCSP3`), and standalone competition CLI (`XCSP3Cli`).
- Primitive-backed `StateInt`, `StateLong`, and `StateBoolean` trail state primitives.
