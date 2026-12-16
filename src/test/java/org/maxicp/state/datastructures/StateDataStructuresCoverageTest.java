/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.state.datastructures;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.maxicp.state.StateManager;
import org.maxicp.state.StateManagerTest;
import org.maxicp.state.StateMap;
import org.maxicp.state.copy.CopyMap;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class StateDataStructuresCoverageTest extends StateManagerTest {

    @ParameterizedTest
    @MethodSource("getStateManager")
    public void testBitSetAndStateSparseBitSetExtraMethods(StateManager sm) {
        BitSet b1 = new BitSet(2);
        b1.set(1);
        b1.set(65);
        BitSet b2 = new BitSet(b1); // deep copy
        BitSet b3 = new BitSet(b1, true); // shared
        b2.set(3);
        b2.unset(65);
        b1.intersect(b2);
        assertTrue(b1.toString().contains("w"));
        b1.union(b2);
        b1.invert();
        b1.clear();
        assertTrue(b3.toString().contains("w0=0"));

        StateSparseBitSet sbs = new StateSparseBitSet(sm, 130);
        StateSparseBitSet.CollectionBitSet col1 = sbs.new CollectionBitSet();
        StateSparseBitSet.CollectionBitSet col2 = sbs.new CollectionBitSet();
        col1.set(1);
        col1.set(5);
        col1.set(70);
        col2.set(5);
        col2.set(70);
        col2.set(100);
        col1.intersect(col2);

        StateSparseBitSet.SupportBitSet sup = sbs.new SupportBitSet();
        sup.set(5);
        sup.set(70);

        sm.saveState();
        sbs.intersect(col1);
        assertTrue(sbs.hasEmptyIntersection(sbs.new CollectionBitSet()));
        assertFalse(sbs.hasEmptyIntersection(sup));
        assertEquals(2, sbs.countIntersection(sup));
        assertNotNull(sbs.toString());

        sbs.remove(sup);
        assertTrue(sbs.isEmpty());
        sm.restoreState();
        assertFalse(sbs.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("getStateManager")
    public void testStateInterval(StateManager sm) {
        StateInterval iv = new StateInterval(sm, 2, 6);
        assertFalse(iv.isEmpty());
        assertEquals(5, iv.size());
        assertEquals(2, iv.min());
        assertEquals(6, iv.max());
        assertTrue(iv.contains(4));
        assertFalse(iv.contains(7));
        assertEquals("{2..6}", iv.toString());

        int[] buf = new int[5];
        assertEquals(5, iv.fillArray(buf));
        assertArrayEquals(new int[]{2, 3, 4, 5, 6}, buf);

        sm.saveState();
        iv.removeBelow(3);
        iv.removeAbove(5);
        assertEquals(3, iv.size());
        iv.removeAllBut(4);
        assertEquals(1, iv.size());
        assertEquals(4, iv.min());
        iv.removeAll();
        assertTrue(iv.isEmpty());
        assertEquals(0, iv.size());
        sm.restoreState();

        assertEquals(5, iv.size());
    }

    @ParameterizedTest
    @MethodSource("getStateManager")
    public void testStateSparseSetAndTriPartitionExtraMethods(StateManager sm) {
        StateSparseSet s = new StateSparseSet(sm, 5, 10);
        sm.saveState();
        s.remove(11);
        s.remove(13);
        int[] excl = new int[5];
        int nExcl = s.fillExcluded(excl);
        assertEquals(2, nExcl);
        assertEquals(Set.of(11, 13), Set.of(excl[0], excl[1]));
        assertNotNull(s.toString());
        sm.restoreState();

        StateTriPartition tp = new StateTriPartition(sm, 5);
        sm.saveState();
        tp.include(0);
        tp.exclude(4);
        int[] poss = new int[5];
        int nPoss = tp.fillPossible(poss);
        assertEquals(3, nPoss);
        assertEquals(Set.of(1, 2, 3), Set.of(poss[0], poss[1], poss[2]));
        assertNotNull(tp.toString());
        sm.restoreState();
    }

    @ParameterizedTest
    @MethodSource("getStateManager")
    public void testStateMapRemoveAndCopyMapConstructor(StateManager sm) {
        StateMap<String, Integer> map = sm.makeStateMap();
        map.put("a", 1);
        map.put("b", 2);
        sm.saveState();
        map.remove("a");
        assertNull(map.get("a"));
        assertEquals(2, map.get("b"));
        map.put("c", 3);
        map.remove("c");
        assertNull(map.get("c"));
        sm.restoreState();
        assertEquals(1, map.get("a"));
        assertEquals(2, map.get("b"));
        assertNull(map.get("c"));
        assertEquals(2, map.size());
        assertFalse(map.isEmpty());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsValue(2));
        if (map instanceof CopyMap) {
            assertEquals(Set.of("a", "b"), map.keySet());
            assertEquals(2, map.values().size());
            assertEquals(2, map.entrySet().size());
            map.putAll(Map.of("d", 4));
            assertEquals(4, map.get("d"));
            map.clear();
            assertTrue(map.isEmpty());
        } else {
            assertThrows(org.maxicp.util.exception.NotImplementedException.class,
                    () -> map.putAll(Map.of("d", 4)));
        }
    }
}
