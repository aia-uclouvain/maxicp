/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints.scheduling;

import org.maxicp.util.exception.InconsistencyException;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Left-to-right global filtering algorithms for the {@link NoOverlap} constraint
 * (Overload Checking, Detectable Precedences, Not-Last, and Edge-Finding),
 * based on Petr Vilim's PhD thesis (2008).
 */
public class NoOverlapLeftToRight {

    public enum Outcome {
        NO_CHANGE, CHANGE, INCONSISTENCY
    }

    public final int[] startMin, endMax;
    private final int[] startMinNew, startMax, duration, endMin;
    int n;
    private final Integer[] permEst, rankEst, permLct, permLst, permEct;

    private final boolean[] inserted;

    private final ThetaTree thetaTree;
    private final ThetaLambdaTree thetaLambdaTree;

    /**
     * Creates a left-to-right NoOverlap filter for at most {@code nMax} activities.
     *
     * @param nMax the maximum number of activities
     */
    public NoOverlapLeftToRight(int nMax) {
        startMin = new int[nMax];
        startMinNew = new int[nMax];
        startMax = new int[nMax];
        duration = new int[nMax];
        endMin = new int[nMax];
        endMax = new int[nMax];

        permEst = new Integer[nMax];
        rankEst = new Integer[nMax];
        permLct = new Integer[nMax];
        permLst = new Integer[nMax];
        permEct = new Integer[nMax];
        inserted = new boolean[nMax];

        thetaTree = new ThetaTree(nMax);
        thetaLambdaTree = new ThetaLambdaTree(nMax);
    }

    /**
     * Computes a virtual {@code +infinity} latest completion time for optional activities
     * such that optional activities never cause an overload or push mandatory activities,
     * while still having their own earliest start times filtered by mandatory activities.
     *
     * @param startMin   earliest start times
     * @param duration   minimum durations
     * @param endMax     latest completion times
     * @param isOptional whether each activity is optional
     * @param n          number of active activities
     * @return a safe virtual horizon strictly greater than any reachable completion time
     */
    public static int optionalHorizon(int[] startMin, int[] duration, int[] endMax, boolean[] isOptional, int n) {
        long maxBase = Long.MIN_VALUE;
        long sumDur = 0;
        long maxDur = 0;
        for (int i = 0; i < n; i++) {
            maxBase = Math.max(maxBase, startMin[i]);
            if (!isOptional[i]) {
                maxBase = Math.max(maxBase, endMax[i]);
            }
            sumDur += duration[i];
            maxDur = Math.max(maxDur, duration[i]);
        }
        long horizon = maxBase + sumDur + maxDur + 1;
        return horizon >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) horizon;
    }

    /**
     * Applies all the filtering algorithms Overload Checker, Not-Last, Detectable Precedence,
     * and Edge-Finding in a loop until a fix point is reached, or an inconsistency is detected.
     * Those algorithms are the ones of Petr Vilim's thesis.
     *
     * @param startMin the minimum start time of each activity
     * @param duration the duration of each activity
     * @param endMax   the maximum end time of each activity
     * @param n        a number between 0 and startMin.length, the number of activities to consider (prefix);
     *                 the remaining entries are ignored
     * @return the outcome of the filtering, either NO_CHANGE, CHANGE or INCONSISTENCY.
     * If a change is detected, the time windows of the instance variables (startMin and endMax) are reduced.
     */
    public Outcome filter(int[] startMin, int[] duration, int[] endMax, int n) {
        if (n == 0) return Outcome.NO_CHANGE;
        update(startMin, duration, endMax, n);
        return fixPoint();
    }

    private Outcome fixPoint() {
        boolean fixed = false;
        boolean changed = false;
        while (!fixed) {
            fixed = true;
            if (!overLoadChecker()) return Outcome.INCONSISTENCY;
            fixed = !detectablePrecedence();
            if (inconsistency()) return Outcome.INCONSISTENCY;
            fixed = fixed & !notLast();
            if (inconsistency()) return Outcome.INCONSISTENCY;
            fixed = fixed & !edgeFinding();
            if (inconsistency()) return Outcome.INCONSISTENCY;
            if (!fixed) changed = true;
        }
        if (changed) return Outcome.CHANGE;
        else return Outcome.NO_CHANGE;
    }

    protected void update(int[] startMin, int[] duration, int[] endMax, int n) {
        this.n = n;
        for (int i = 0; i < n; i++) {
            this.startMin[i] = startMin[i];
            this.startMinNew[i] = startMin[i];
            this.startMax[i] = endMax[i] - duration[i];
            this.duration[i] = duration[i];
            this.endMin[i] = startMin[i] + duration[i];
            this.endMax[i] = endMax[i];

            this.permEst[i] = i;
            this.permLct[i] = i;
            this.permLst[i] = i;
            this.permEct[i] = i;
        }
        Arrays.sort(permEst, 0, n, Comparator.comparingInt(i -> startMin[i]));
        for (int i = 0; i < n; i++) {
            rankEst[permEst[i]] = i;
        }
    }

    /**
     * @return false if the overload checker detects an overload, true if no overload is detected
     */
    protected boolean overLoadChecker() {
        if (n == 0) return true;
        update(startMin, duration, endMax, n);
        Arrays.sort(permLct, 0, n, Comparator.comparingInt(i -> endMax[i]));
        thetaTree.reset();
        for (int i = 0; i < n; i++) {
            int activity = permLct[i];
            thetaTree.insert(rankEst[activity], startMin[activity], duration[activity]);
            if (thetaTree.getEct() > endMax[activity]) {
                return false;
            }
        }
        return true;
    }

    /**
     * @return true if one domain was changed by the detectable precedence algo
     */
    protected boolean detectablePrecedence() {
        if (n <= 1) return false;
        update(startMin, duration, endMax, n);
        Arrays.sort(permLst, 0, n, Comparator.comparingInt(i -> endMax[i] - duration[i]));
        Arrays.sort(permEct, 0, n, Comparator.comparingInt(i -> startMin[i] + duration[i]));
        Arrays.fill(inserted, 0, n, false);
        int idxj = 0; // j = permLst[idxj];
        thetaTree.reset();
        for (int i = 0; i < n; i++) {
            int acti = permEct[i];
            while (idxj < n && endMin[acti] > startMax[permLst[idxj]]) {
                int j = permLst[idxj];
                inserted[j] = true;
                thetaTree.insert(rankEst[j], startMin[j], duration[j]);
                idxj++;
            }
            if (inserted[acti]) {
                thetaTree.remove(rankEst[acti]);
                startMinNew[acti] = Math.max(startMin[acti], thetaTree.getEct());
                thetaTree.insert(rankEst[acti], startMin[acti], duration[acti]);
            } else {
                startMinNew[acti] = Math.max(startMin[acti], thetaTree.getEct());
            }
        }

        boolean changed = false;
        for (int i = 0; i < n; i++) {
            changed |= startMinNew[i] > startMin[i];
            startMin[i] = startMinNew[i];
        }
        return changed;
    }

    /**
     * @return true if one domain was changed by the not last algo
     */
    protected boolean notLast() {
        if (n <= 1) return false;
        update(startMin, duration, endMax, n);
        boolean changed = false;
        Arrays.sort(permLst, 0, n, Comparator.comparingInt(i -> startMax[i]));
        Arrays.sort(permLct, 0, n, Comparator.comparingInt(i -> endMax[i]));
        Arrays.fill(inserted, 0, n, false);
        int idxj = 0;
        int j = permLst[idxj];
        thetaTree.reset();
        for (int i = 0; i < n; i++) {
            int acti = permLct[i];
            while (idxj < n && endMax[acti] > startMax[permLst[idxj]]) {
                j = permLst[idxj];
                inserted[j] = true;
                thetaTree.insert(rankEst[j], startMin[j], duration[j]);
                idxj++;
            }
            if (inserted[acti]) {
                thetaTree.remove(rankEst[acti]);
                if (thetaTree.getEct() > startMax[acti]) {
                    if (startMax[j] < endMax[acti]) {
                        endMax[acti] = startMax[j];
                        changed = true;
                    }
                    endMax[acti] = startMax[j];
                }
                thetaTree.insert(rankEst[acti], startMin[acti], duration[acti]);
            } else {
                if (thetaTree.getEct() > startMax[acti]) {
                    if (startMax[j] < endMax[acti]) {
                        endMax[acti] = startMax[j];
                        changed = true;
                    }
                }
            }
        }
        return changed;
    }

    /**
     * @return true if one domain was changed by the edge finding algo
     */
    protected boolean edgeFinding() {
        if (n <= 1) return false;
        update(startMin, duration, endMax, n);
        thetaLambdaTree.reset();
        for (int i = 0; i < n; i++) {
            int acti = permEst[i];
            thetaLambdaTree.insertTheta(i, startMin[acti], duration[acti]);
        }
        boolean changed = false;
        Arrays.sort(permLct, 0, n, (a, b) -> Integer.compare(endMax[b], endMax[a]));
        int j = 0;
        int actj = permLct[j];
        while (j < n - 1) {
            if (thetaLambdaTree.getThetaEct() > endMax[actj]) {
                throw InconsistencyException.INCONSISTENCY;
            }
            thetaLambdaTree.moveFromThetaToLambda(rankEst[actj]);
            actj = permLct[++j];
            while (thetaLambdaTree.getThetaLambdaEct() > endMax[actj]) {
                int i = thetaLambdaTree.getResponsibleForThetaLambdaEct();
                if (i == ThetaLambdaTree.UNDEF) {
                    throw InconsistencyException.INCONSISTENCY;
                }
                int acti = permEst[i];
                int oldStartMin = startMin[acti];
                startMin[acti] = Math.max(startMin[acti], thetaLambdaTree.getThetaEct());
                changed = changed || startMin[acti] > oldStartMin;
                thetaLambdaTree.remove(i);
            }
        }
        return changed;
    }

    private boolean inconsistency() {
        for (int i = 0; i < n; i++) {
            if (startMin[i] > endMax[i]) return true;
        }
        return false;
    }
}
