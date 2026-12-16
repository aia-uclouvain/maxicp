/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.util.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InconsistencyExceptionTest {

    @Test
    public void testDefaultStackTraceDisabled() {
        if (!InconsistencyException.isStackTraceEnabled()) {
            InconsistencyException e = new InconsistencyException();
            assertEquals(0, e.getStackTrace().length);
            assertEquals("inconsistency", e.toString());
        }
    }

    @Test
    public void testStackTraceToggleableConstructors() {
        InconsistencyException withoutTrace = new InconsistencyException(false);
        assertEquals(0, withoutTrace.getStackTrace().length);

        InconsistencyException withTrace = new InconsistencyException(true);
        assertTrue(withTrace.getStackTrace().length > 0);
        assertEquals("testStackTraceToggleableConstructors", withTrace.getStackTrace()[0].getMethodName());
    }

    @Test
    public void testMessageAndSingletonCompatibility() {
        InconsistencyException withMsg = new InconsistencyException("domain wiped out");
        assertEquals("inconsistency: domain wiped out", withMsg.toString());
        assertEquals("domain wiped out", withMsg.getMessage());

        assertNotNull(InconsistencyException.INCONSISTENCY);
        assertEquals(0, InconsistencyException.INCONSISTENCY.getStackTrace().length);
        assertEquals("inconsistency", InconsistencyException.INCONSISTENCY.toString());
    }
}
