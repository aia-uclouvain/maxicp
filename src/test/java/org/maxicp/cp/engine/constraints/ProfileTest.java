/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.cp.engine.constraints;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ProfileTest {

    @Test
    public void testEmptyAndOverlappingRectangles() {
        Profile empty = new Profile();
        assertEquals(1, empty.size());
        assertEquals(0, empty.get(0).height());
        assertEquals(0, empty.rectangleIndex(0));
        assertEquals(-1, empty.rectangleIndex(Integer.MAX_VALUE));

        Profile.Rectangle r1 = new Profile.Rectangle(0, 5, 2);
        Profile.Rectangle r2 = new Profile.Rectangle(3, 8, 3);
        Profile.Rectangle r3 = new Profile.Rectangle(10, 12, 1);
        assertEquals(0, r1.start());
        assertEquals(5, r1.end());
        assertEquals(5L, r1.dur());
        assertEquals(2, r1.height());
        assertTrue(r1.toString().contains("h:2"));

        Profile p = new Profile(r1, r2, r3);
        assertEquals(p.size(), p.rectangles().length);
        assertEquals(0, p.get(p.rectangleIndex(-1)).height());
        assertEquals(2, p.get(p.rectangleIndex(0)).height());
        assertEquals(2, p.get(p.rectangleIndex(2)).height());
        assertEquals(5, p.get(p.rectangleIndex(3)).height());
        assertEquals(5, p.get(p.rectangleIndex(4)).height());
        assertEquals(3, p.get(p.rectangleIndex(5)).height());
        assertEquals(3, p.get(p.rectangleIndex(7)).height());
        assertEquals(0, p.get(p.rectangleIndex(8)).height());
        assertEquals(1, p.get(p.rectangleIndex(10)).height());
        assertEquals(0, p.get(p.rectangleIndex(12)).height());
        assertNotNull(p.toString());
    }
}
