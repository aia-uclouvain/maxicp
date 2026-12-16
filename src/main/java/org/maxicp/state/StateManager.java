/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.state;

import java.util.function.Supplier;

/**
 * The StateManager exposes
 * all the mechanisms and data-structures
 * needed to implement a depth-first-search
 * with reversible states.
 */
public interface StateManager {

    /**
     * Stores the current state
     * such that it can be recovered using restoreState()
     * Increase the level by 1
     */
    void saveState();


    /**
     * Restores state as it was at getLevel()-1
     * Decrease the level by 1
     */
    void restoreState();

    /**
     * Restores the state up the the given level.
     *
     * @param level the level, a non negative number between 0 and {@link #getLevel()}
     */
    void restoreStateUntil(int level);

    /**
     * Add a listener that is notified each time the {@link #restoreState()}
     * is called.
     *
     * @param listener the listener to be notified
     */
    void onRestore(Runnable listener);

    /**
     * Returns the current level.
     * It is increased at each {@link #saveState()}
     * and decreased at each {@link #restoreState()}.
     * It is initially equal to -1.
     * @return the level
     */
    int getLevel();

    /**
     * Creates a stateful reference (restorable).
     *
     * @param <T>       the type of the referenced value
     * @param initValue the initial value
     * @return a {@link State} object wrapping {@code initValue}
     */
    <T> State<T> makeStateRef(T initValue);

    /**
     * Creates a Stateful integer (restorable)
     *
     * @param initValue the initial setValue
     * @return a StateInt object wrapping the initValue
     */
    StateInt makeStateInt(int initValue);

    /**
     * Creates a Stateful long (restorable)
     *
     * @param initValue the initial setValue
     * @return a StateLong object wrapping the initValue
     */
    StateLong makeStateLong(long initValue);

    /**
     * Creates a Stateful boolean (restorable)
     *
     * @param initValue the initial setValue
     * @return a StateBoolean object wrapping the initValue
     */
    StateBoolean makeStateBoolean(boolean initValue);

    /**
     * Creates a stateful map (restorable).
     *
     * @param <K> the type of keys maintained by the map
     * @param <V> the type of mapped values
     * @return a reference to the stateful map
     */
    <K, V> StateMap<K,V> makeStateMap();

    /**
     * Higher-order function that preserves the state prior to calling body and restores it after.
     *
     * @param body the first-order function to execute.
     */
    default void withNewState(Runnable body) {
        final int level = getLevel();
        saveState();
        try {
            body.run();
        }
        finally {
            restoreStateUntil(level);
        }
    }

    /**
     * Higher-order function that preserves the state prior to calling {@code body},
     * restores it afterwards, and returns the computed result.
     *
     * @param <T>  the return type of the supplier
     * @param body the supplier to execute within a saved state
     * @return the value returned by {@code body}
     */
    default <T> T withNewState(Supplier<T> body) {
        final int level = getLevel();
        saveState();
        try {
            return body.get();
        }
        finally {
            restoreStateUntil(level);
        }
    }
}

