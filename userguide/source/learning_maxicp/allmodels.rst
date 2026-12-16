.. _allmodels:

*****************************************************************
List of Example Models
*****************************************************************

The project ships two parallel sets of example models.

Raw API examples
==================

Package:
`org.maxicp.cp.examples.raw <https://github.com/aia-uclouvain/maxicp/tree/main/src/main/java/org/maxicp/cp/examples/raw>`__

These examples use MaxiCP's **raw implementation objects** directly, giving full control
over the CP solver internals. They are the closest to what you write when implementing
custom constraints or search heuristics.

.. list-table::
   :widths: 30 70
   :header-rows: 1

   * - Example
     - Description
   * - `CVRPTWSeqVar <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/CVRPTWSeqVar.java>`__
     - Capacitated Vehicle Routing Problem with Time Windows using sequence variables and insertion search.
   * - `DARP <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/darp/DARP.java>`__
     - Single-vehicle Dial-A-Ride Problem with deadlines using successor/predecessor variables.
   * - `DARPSeqVar <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/darp/DARPSeqVar.java>`__
     - Multi-vehicle Dial-A-Ride Problem with time windows, capacity, and ride-time limits using sequence variables.
   * - `FlexibleJobShop <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/FlexibleJobShop.java>`__
     - Flexible Job-Shop Scheduling with optional interval variables and ``alternative`` constraints.
   * - `InventoryScheduling <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/InventoryScheduling.java>`__
     - Single-Machine Inventory Scheduling with release dates and cumulative reservoir constraints.
   * - `JobShop <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/JobShop.java>`__
     - Job-Shop Scheduling with ``noOverlap`` and ``BlackBoxSearch``.
   * - `MagicSerie <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/MagicSerie.java>`__
     - Magic Series with redundant linear constraints.
   * - `MagicSquare <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/magicsquare/MagicSquare.java>`__
     - Magic Square with ``AllDifferentDC`` and ``BlackBoxSearch``.
   * - `MagicSquareVOLNS <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/magicsquare/MagicSquareVOLNS.java>`__
     - Magic Square solved with Variable Objective Large Neighborhood Search (VOLNS).
   * - `MaxIndependentSet <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/MaxIndependentSet.java>`__
     - Maximum Independent Set of a graph using a set variable (``CPSetVar``).
   * - `NQueens <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/nqueens/NQueens.java>`__
     - N-Queens with first-fail binary search.
   * - `NQueensReplay <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/nqueens/NQueensReplay.java>`__
     - N-Queens demonstrating search-tree recording and replay with ``DFSLinearizer``.
   * - `NQueensSearchTree <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/nqueens/NQueensSearchTree.java>`__
     - N-Queens with search-tree recording (``DFSTreeRecorder``) and TikZ export.
   * - `NurseScheduling <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/NurseScheduling.java>`__
     - Nurse Scheduling across shifts and services with days-off and experience constraints.
   * - `PerfectSquare <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/PerfectSquare.java>`__
     - Perfect Square tiling using interval variables and cumulative functions along X and Y axes.
   * - `ProducerConsumer <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/ProducerConsumer.java>`__
     - RCPSP with Consumption and Production of Resources (RCPSP-CPR) using ``alwaysIn``.
   * - `QAP <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/QAP.java>`__
     - Quadratic Assignment Problem solved with Large Neighborhood Search (LNS).
   * - `RCPSP <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/RCPSP.java>`__
     - Resource-Constrained Project Scheduling with cumulative functions and ``BlackBoxSearch``.
   * - `SMIC <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/SMIC.java>`__
     - Single Machine with Inventory Constraints (loading and unloading jobs).
   * - `SMoney <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/SMoney.java>`__
     - Send + More = Money cryptarithmetic puzzle.
   * - `ShipLoading <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/ShipLoading.java>`__
     - Ship Loading Scheduling with variable durations/heights and fixed task areas.
   * - `SportScheduling <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/SportScheduling.java>`__
     - Round-robin Sport Scheduling over weeks and periods.
   * - `TSP <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/tsp/TSP.java>`__
     - Traveling Salesman Problem using successor variables, ``circuit``, and ``CostAllDifferentDC``.
   * - `TSPBoundImpact <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/tsp/TSPBoundImpact.java>`__
     - Traveling Salesman Problem solved with Bound-Impact Value Selection (BIVS).
   * - `TSPSeqVarCustomSearch <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/tsp/TSPSeqVarCustomSearch.java>`__
     - Traveling Salesman Problem using a sequence variable and minimum-detour insertion search.
   * - `TSPSeqVarLNS <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/tsp/TSPSeqVarLNS.java>`__
     - Traveling Salesman Problem using a sequence variable and ``RelaxedSequence`` LNS.
   * - `TSPTW <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/tsptw/TSPTW.java>`__
     - Traveling Salesman Problem with Time Windows using a position-based routing model.
   * - `TSPTWScheduling <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/tsptw/TSPTWScheduling.java>`__
     - Traveling Salesman Problem with Time Windows using interval variables and ``NoOverlapWithPosition``.
   * - `TSPTWSeqVar <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/tsptw/TSPTWSeqVar.java>`__
     - Traveling Salesman Problem with Time Windows using a sequence variable (``CPSeqVar``).
   * - `TSPTWSuccessor <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/raw/tsptw/TSPTWSuccessor.java>`__
     - Traveling Salesman Problem with Time Windows using a successor-based ``Circuit`` model.

Modeling API examples
======================

Package:
`org.maxicp.cp.examples.modeling <https://github.com/aia-uclouvain/maxicp/tree/main/src/main/java/org/maxicp/cp/examples/modeling>`__

These examples use the **high-level symbolic modeling API**, which is then instantiated
into raw CP objects. They are more concise and give access to the full range of MaxiCP
features including embarrassingly parallel search.

.. list-table::
   :widths: 30 70
   :header-rows: 1

   * - Example
     - Description
   * - `CuSP <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/CuSP.java>`__
     - Cumulative Scheduling Problem (single shared renewable resource).
   * - `DARPSeqVar <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/DARPSeqVar.java>`__
     - Multi-vehicle Dial-A-Ride Problem with sequence variables.
   * - `Eternity <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/Eternity.java>`__
     - Eternity II edge-matching puzzle.
   * - `FlexibleJobShop <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/FlexibleJobShop.java>`__
     - Flexible Job-Shop Scheduling with optional intervals and ``alternative`` constraints.
   * - `JobShop <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/JobShop.java>`__
     - Job-Shop Scheduling using the modeling API.
   * - `MagicSquare <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/MagicSquare.java>`__
     - Magic Square using the modeling API and ``BlackBoxSearch``.
   * - `NQueens <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/nqueens/NQueens.java>`__
     - N-Queens using ``ModelDispatcher`` and first-fail depth-first search.
   * - `NQueensBlackBox <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/nqueens/NQueensBlackBox.java>`__
     - N-Queens solved with ``ModelingBlackBox``.
   * - `NQueensEPS <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/nqueens/NQueensEPS.java>`__
     - N-Queens solved with Embarrassingly Parallel Search (EPS).
   * - `NQueensSearchTree <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/nqueens/NQueensSearchTree.java>`__
     - N-Queens with search-tree recording (``DFSTreeRecorder``) and TikZ export.
   * - `NQueensSearchTreeWithBranchingLabels <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/nqueens/NQueensSearchTreeWithBranchingLabels.java>`__
     - N-Queens exporting a TikZ search tree annotated with custom LaTeX branch labels.
   * - `PDPSeqVar <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/PDPSeqVar.java>`__
     - Capacitated Pickup and Delivery Problem with sequence variables.
   * - `PerfectSquare <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/PerfectSquare.java>`__
     - Perfect Square tiling using interval variables and cumulative functions.
   * - `ProducerConsumer <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/ProducerConsumer.java>`__
     - RCPSP with Consumption and Production of Resources (RCPSP-CPR).
   * - `QAP <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/QAP.java>`__
     - Quadratic Assignment Problem.
   * - `RCPSP <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/RCPSP.java>`__
     - Resource-Constrained Project Scheduling using the modeling API and ``BlackBoxSearch``.
   * - `SMIC <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/SMIC.java>`__
     - Single Machine with Inventory Constraints (loading and unloading jobs).
   * - `ShipLoading <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/ShipLoading.java>`__
     - Ship Loading Scheduling with variable durations/heights and fixed task areas.
   * - `SportScheduling <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/SportScheduling.java>`__
     - Round-robin Sport Scheduling over weeks and periods.
   * - `StableMarriage <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/StableMarriage.java>`__
     - Stable Marriage matching problem.
   * - `Steel <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/Steel.java>`__
     - Steel Mill Slab Design Problem.
   * - `TSP <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/tsp/TSP.java>`__
     - Traveling Salesman Problem using successor variables and ``circuit``.
   * - `TSPBoundImpact <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/tsp/TSPBoundImpact.java>`__
     - Traveling Salesman Problem solved with Bound-Impact Value Selection (BIVS).
   * - `TSPSeqVar <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/tsp/TSPSeqVar.java>`__
     - Traveling Salesman Problem modeled with a sequence variable (``SeqVar``).
   * - `TSPTW <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/tsptw/TSPTW.java>`__
     - Traveling Salesman Problem with Time Windows using a position-based routing model.
   * - `TSPTWScheduling <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/tsptw/TSPTWScheduling.java>`__
     - Traveling Salesman Problem with Time Windows using interval variables and ``noOverlap`` with positions.
   * - `TSPTWSeqVar <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/tsptw/TSPTWSeqVar.java>`__
     - Traveling Salesman Problem with Time Windows using a sequence variable (``SeqVar``).
   * - `TSPTWSuccessor <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/tsptw/TSPTWSuccessor.java>`__
     - Traveling Salesman Problem with Time Windows using a successor-based ``circuit`` model.
   * - `VRPTWSeqVar <https://github.com/aia-uclouvain/maxicp/blob/main/src/main/java/org/maxicp/cp/examples/modeling/VRPTWSeqVar.java>`__
     - Vehicle Routing Problem with Time Windows using sequence variables.

We recommend using the **modeling API** for most use cases:
it is more user-friendly, supports model transformations, and enables parallelization
out of the box.
