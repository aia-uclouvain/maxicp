/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.core;

import org.maxicp.modeling.ModelProxy;
import org.maxicp.state.StateBoolean;
import org.maxicp.state.StateInt;
import org.maxicp.state.datastructures.StateStack;
import org.maxicp.util.exception.InconsistencyException;

import java.util.function.Consumer;

import static org.maxicp.Constants.HORIZON;
import static org.maxicp.util.exception.InconsistencyException.INCONSISTENCY;


/**
 * TODO
 *
 * @author Pierre Schaus
 */
public class CPIntervalVarImpl implements CPIntervalVar {

    private CPSolver cp;
    private StateStack<CPConstraint> onChange;


    // start + length = end

    StateInt startMin, startMax, endMin, endMax, lengthMin, lengthMax;

    StateBoolean isPresent, isAbsent;

    CPBoolVar b; // status variable (true if present, false if absent)

    public CPIntervalVarImpl(CPSolver cp) {
        this(cp, 0, HORIZON, 0, HORIZON, 0, HORIZON);
    }

    public CPIntervalVarImpl(CPSolver cp, int startMin, int startMax, int endMin, int endMax, int lengthMin, int lengthMax) {
        this.cp = cp;

        int lMin = Math.max(0, lengthMin);
        int lMax = lengthMax;
        int sMin = startMin;
        int sMax = startMax;
        int eMin = endMin;
        int eMax = endMax;

        // Propagate start + length = end to initial bound fixpoint (overflow-safe)
        for (int pass = 0; pass < 2; pass++) {
            eMin = Math.max(eMin, clampAdd(sMin, lMin));
            eMax = Math.min(eMax, clampAdd(sMax, lMax));
            sMin = Math.max(sMin, clampSub(eMin, lMax));
            sMax = Math.min(sMax, clampSub(eMax, lMin));
            lMin = Math.max(lMin, clampSub(eMin, sMax));
            lMax = Math.min(lMax, clampSub(eMax, sMin));
        }

        boolean infeasible = sMin > sMax || eMin > eMax || lMin > lMax;

        this.startMin = cp.getStateManager().makeStateInt(sMin);
        this.startMax = cp.getStateManager().makeStateInt(sMax);
        this.endMin = cp.getStateManager().makeStateInt(eMin);
        this.endMax = cp.getStateManager().makeStateInt(eMax);
        this.lengthMin = cp.getStateManager().makeStateInt(lMin);
        this.lengthMax = cp.getStateManager().makeStateInt(lMax);
        this.isPresent = cp.getStateManager().makeStateBoolean(false);
        this.isAbsent = cp.getStateManager().makeStateBoolean(infeasible);

        onChange = new StateStack<>(cp.getStateManager());

        this.b = new CPBoolVar() {
            @Override
            public boolean isTrue() {
                return isPresent.value();
            }

            @Override
            public boolean isFalse() {
                return isAbsent.value();
            }

            @Override
            public void fix(boolean b) {
                if (b) {
                    setPresent();
                } else {
                    setAbsent();
                }
            }

            @Override
            public CPSolver getSolver() {
                return cp;
            }

            @Override
            public void whenFixed(Runnable f) {
                onChange.push(constraintClosure(f));
            }

            @Override
            public void whenBoundChange(Runnable f) {
                onChange.push(constraintClosure(f));
            }

            @Override
            public void whenDomainChange(Runnable f) {
                onChange.push(constraintClosure(f));
            }

            @Override
            public void whenDomainChange(Consumer<DeltaCPIntVar> f) {
                CPConstraint c = new CPConstraintClosureWithDelta(cp,this,f);
                getSolver().post(c, false);
            }

            @Override
            public void propagateOnDomainChange(CPConstraint c) {
                onChange.push(c);
            }

            @Override
            public void propagateOnFix(CPConstraint c) {
                onChange.push(c);
            }

            @Override
            public void propagateOnBoundChange(CPConstraint c) {
                onChange.push(c);
            }

            @Override
            public int min() {
                if (isPresent.value()) {
                    return 1;
                } else {
                    return 0;
                }
            }

            @Override
            public int max() {
                if (isAbsent.value()) {
                    return 0;
                } else {
                    return 1;
                }
            }

            @Override
            public boolean isFixed() {
                return isPresent.value() || isAbsent.value();
            }

            @Override
            public void remove(int v) {
                if (v == 0) {
                    setPresent();
                } else if (v == 1) {
                    setAbsent();
                }
            }

            @Override
            public void fix(int v) {
                if (v == 0) {
                    setAbsent();
                } else if (v == 1) {
                    setPresent();
                } else {
                    throw INCONSISTENCY;
                }
            }

            @Override
            public void removeBelow(int v) {
                if (v >= 1) {
                    if (v == 1) {
                        setPresent();
                    } else {
                        throw INCONSISTENCY;
                    }
                }
            }

            @Override
            public void removeAbove(int v) {
                if (v <= 0) {
                    if (v == 0) {
                        setAbsent();
                    } else {
                        throw INCONSISTENCY;
                    }
                }
            }

            @Override
            public int fillDeltaArray(int oldMin, int oldMax, int oldSize, int[] dest) {
                int size = size();
                if (oldSize == size) {
                    return 0; // no difference
                } else { // either the min or the max differ
                    // the current domain must have shrink since the last call
                    if (oldMin != min()) { // min has changed
                        dest[0] = 0;
                    } else { // max has changed
                        dest[0] = 1;
                    }
                    return 1;
                }
            }

            @Override
            public DeltaCPIntVar delta(CPConstraint c) {
                DeltaCPIntVar delta = new DeltaCPIntVarImpl(this);
                c.registerDelta(delta);
                return delta;
            }

            @Override
            public ModelProxy getModelProxy() {
                return cp.getModelProxy();
            }

            @Override
            public String toString() {
                if (isTrue()) return "true";
                else if (isFalse()) return "false";
                else return "{false,true}";
            }
        };
    }

    @Override
    public CPSolver getSolver() {
        return cp;
    }

    @Override
    public void propagateOnChange(CPConstraint c) {
        onChange.push(c);
    }

    protected void scheduleAll() {
        for (int i = 0; i < onChange.size(); i++) {
            cp.schedule(onChange.get(i));
        }
    }

    private CPConstraint constraintClosure(Runnable f) {
        CPConstraint c = new CPConstraintClosure(cp, f);
        getSolver().post(c, false);
        return c;
    }

    @Override
    public int startMin() {
        return startMin.value();
    }

    @Override
    public int startMax() {
        return startMax.value();
    }

    @Override
    public int endMin() {
        return endMin.value();
    }

    @Override
    public int endMax() {
        return endMax.value();
    }

    @Override
    public int lengthMin() {
        return lengthMin.value();
    }

    @Override
    public int lengthMax() {
        return lengthMax.value();
    }

    @Override
    public boolean isPresent() {
        return isPresent.value();
    }

    @Override
    public boolean isAbsent() {
        return isAbsent.value();
    }

    @Override
    public boolean isOptional() {
        return !isPresent() && !isAbsent();
    }

    @Override
    public boolean isFixed() {
        return isAbsent() || (isPresent() && (startMin() == startMax()) && (lengthMin() == lengthMax()));
    }

    private static int clampAdd(int a, int b) {
        long res = (long) a + b;
        if (res > Integer.MAX_VALUE) return Integer.MAX_VALUE;
        if (res < Integer.MIN_VALUE) return Integer.MIN_VALUE;
        return (int) res;
    }

    private static int clampSub(int a, int b) {
        long res = (long) a - b;
        if (res > Integer.MAX_VALUE) return Integer.MAX_VALUE;
        if (res < Integer.MIN_VALUE) return Integer.MIN_VALUE;
        return (int) res;
    }

    @Override
    public void setStartMin(int v) {
        if (v > startMax.value()) {
            setAbsent();
        } else if (v > startMin.value()) {
            lengthMax.setValue(Math.min(clampSub(endMax.value(), v), lengthMax.value()));
            endMin.setValue(Math.max(clampAdd(v, lengthMin.value()), endMin.value()));
            startMin.setValue(v);
            scheduleAll();
        }
    }

    @Override
    public void setStartMax(int v) {
        if (v < startMin.value()) {
            setAbsent();
        } else if (v < startMax.value()) {
            lengthMin.setValue(Math.max(clampSub(endMin.value(), v), lengthMin.value()));
            endMax.setValue(Math.min(clampAdd(v, lengthMax.value()), endMax.value()));
            startMax.setValue(v);
            scheduleAll();
        }
    }

    @Override
    public void setStart(int v) {
        setStartMax(v);
        setStartMin(v);
    }

    @Override
    public void setEndMin(int v) {
        if (v > endMax.value()) {
            setAbsent();
        } else if (v > endMin()) {
            lengthMin.setValue(Math.max(clampSub(v, startMax.value()), lengthMin.value()));
            startMin.setValue(Math.max(clampSub(v, lengthMax.value()), startMin.value()));
            endMin.setValue(v);
            scheduleAll();
        }
    }

    @Override
    public void setEndMax(int v) {
        if (v < endMin.value()) {
            setAbsent();
        } else if (v < endMax.value()) {
            lengthMax.setValue(Math.min(clampSub(v, startMin.value()), lengthMax.value()));
            startMax.setValue(Math.min(clampSub(v, lengthMin.value()), startMax.value()));
            endMax.setValue(v);
            scheduleAll();
        }
    }

    @Override
    public void setEnd(int v) {
        setEndMax(v);
        setEndMin(v);
    }

    @Override
    public void setLengthMin(int v) {
        if (v > lengthMax.value()) {
            setAbsent();
        } else if (v > lengthMin.value()) {
            endMin.setValue(Math.max(clampAdd(startMin.value(), v), endMin.value()));
            startMax.setValue(Math.min(clampSub(endMax.value(), v), startMax.value()));
            lengthMin.setValue(v);
            scheduleAll();
        }
    }

    @Override
    public void setLengthMax(int v) {
        if (v < lengthMin.value()) {
            setAbsent();
        } else if (v < lengthMax.value()) {
            endMax.setValue(Math.min(clampAdd(startMax.value(), v), endMax.value()));
            startMin.setValue(Math.max(clampSub(endMin.value(), v), startMin.value()));
            lengthMax.setValue(v);
            scheduleAll();
        }
    }

    @Override
    public void setLength(int v) {
        setLengthMin(v);
        setLengthMax(v);
    }

    @Override
    public void setPresent() {
        if (isAbsent.value()) {
            throw INCONSISTENCY;
        }
        if (!isPresent.value()) {
            isPresent.setValue(true);
            isAbsent.setValue(false);
            scheduleAll();
        }
    }

    @Override
    public void setAbsent() {
        if (isPresent.value()) {
            throw INCONSISTENCY;
        }
        if (!isAbsent.value()) {
            isPresent.setValue(false);
            isAbsent.setValue(true);
            scheduleAll();
        }
    }

    public CPBoolVar status() {
        return b;
    }

    @Override
    public int slack() {
        return endMax.value() - startMin.value() - lengthMin.value();
    }

    @Override
    public String toString() {
        return show();
        //return "present ? "+isPresent+" absent ? "+isAbsent+" start ∈ ["+startMin+","+startMax+"],  length ∈ ["+lengthMin+","+lengthMax+"], end ∈ ["+endMin+","+endMax+"]";
    }

    @Override
    public ModelProxy getModelProxy() {
        return getSolver().getModelProxy();
    }
}
