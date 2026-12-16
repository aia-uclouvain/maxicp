/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.util.exception;

/**
 * Exception thrown by constraints, variable domains, and search procedures to signal
 * that the current state is inconsistent and must trigger backtracking.
 *
 * <p>For performance, stack trace generation is disabled by default because
 * inconsistencies are part of normal backtracking control flow. To enable full stack
 * traces when debugging, pass the JVM system property
 * {@code -Dmaxicp.inconsistency.stacktrace=true} (or set the environment variable
 * {@code MAXICP_INCONSISTENCY_STACKTRACE=true}).</p>
 */
public class InconsistencyException extends RuntimeException {

    /**
     * JVM system property controlling whether stack traces are captured ({@code false} by default).
     */
    public static final String STACK_TRACE_PROPERTY = "maxicp.inconsistency.stacktrace";

    /**
     * Fallback environment variable controlling whether stack traces are captured ({@code false} by default).
     */
    public static final String STACK_TRACE_ENV = "MAXICP_INCONSISTENCY_STACKTRACE";

    private static final boolean STACK_TRACE_ENABLED =
            Boolean.getBoolean(STACK_TRACE_PROPERTY)
                    || Boolean.parseBoolean(System.getenv(STACK_TRACE_ENV));

    /**
     * Shared stackless instance kept for backwards compatibility.
     * Prefer {@code throw new InconsistencyException()} so that stack traces can be
     * enabled on demand via {@code -Dmaxicp.inconsistency.stacktrace=true}.
     */
    public static final InconsistencyException INCONSISTENCY = new InconsistencyException(false);

    private static final long serialVersionUID = 1240061199250453776L;

    /**
     * Creates a new inconsistency exception. Stack traces are omitted by default and
     * captured when {@value #STACK_TRACE_PROPERTY} (or {@value #STACK_TRACE_ENV}) is {@code true}.
     */
    public InconsistencyException() {
        this(STACK_TRACE_ENABLED);
    }

    /**
     * Creates a new inconsistency exception with an optional diagnostic message.
     *
     * @param message diagnostic message describing the inconsistency
     */
    public InconsistencyException(String message) {
        this(message, STACK_TRACE_ENABLED);
    }

    InconsistencyException(boolean writableStackTrace) {
        this(null, writableStackTrace);
    }

    InconsistencyException(String message, boolean writableStackTrace) {
        super(message, null, false, writableStackTrace);
    }

    /**
     * Returns whether stack trace generation is currently enabled for new instances.
     *
     * @return {@code true} if stack traces are enabled via {@value #STACK_TRACE_PROPERTY}
     *         or {@value #STACK_TRACE_ENV}
     */
    public static boolean isStackTraceEnabled() {
        return STACK_TRACE_ENABLED;
    }

    @Override
    public String toString() {
        String msg = getMessage();
        return msg == null ? "inconsistency" : "inconsistency: " + msg;
    }
}
