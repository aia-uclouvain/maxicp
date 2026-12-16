/*
 * MaxiCP is under MIT License
 * Copyright (c) 2023-2026 UCLouvain
 * Authors: Pierre Schaus, Guillaume Derval, Augustin Delecluse, Laurent Michel, Pascal Van Hentenryck
 */

package org.maxicp.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.maxicp.util.algo.Tree;
import org.maxicp.util.io.InputReader;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UtilCoverageTest {

    @TempDir
    Path tempDir;

    @Test
    public void testArraysUtilities() {
        int[] a = new int[]{3, 1, 5, 2};
        assertEquals(2, Arrays.argMax(a));
        assertEquals(1, Arrays.argMin(a));
        assertEquals(5, Arrays.max(a));
        assertEquals(1, Arrays.min(a));
        assertEquals(11, Arrays.sum(a));
        assertEquals(30, Arrays.prod(a));
        assertEquals(6.0, Arrays.sum(new double[]{1.5, 2.0, 2.5}), 1e-9);

        double[] sm = Arrays.softMax(new int[]{1, 2, 3});
        assertEquals(1.0, Arrays.sum(sm), 1e-9);
        int idx = Arrays.argSoftMax(new int[]{1, 2, 3});
        assertTrue(idx >= 0 && idx < 3);
        assertEquals(0, Arrays.argProb(new double[]{1.0, 0.0}));
        assertEquals(1, Arrays.argProb(new double[]{0.0, 0.0}));

        int[][] m = new int[][]{{1, 2, 3}, {4, 5, 6}};
        assertEquals(6, Arrays.max(m));
        assertEquals(1, Arrays.min(m));
        assertEquals(21, Arrays.sum(m));
        assertArrayEquals(new int[]{1, 4}, Arrays.getSlice(m, 0));
        assertArrayEquals(new int[]{2, 5}, Arrays.getSlice(m, 1));
        assertArrayEquals(new int[]{7, 7, 7}, Arrays.replicate(7, 3));

        Integer[][] boxed = new Integer[][]{{1, 2}, {3, 4}};
        assertEquals(List.of(1, 2, 3, 4), Arrays.flatten(boxed));

        int[] perm = Arrays.getRandomPermutation(5, 42);
        assertEquals(5, perm.length);
        assertEquals(10, Arrays.sum(perm));

        int[] nums = new int[]{10, 20, 30};
        Arrays.applyPermutation(nums, new int[]{2, 0, 1});
        assertArrayEquals(new int[]{30, 10, 20}, nums);

        String[] words = new String[]{"c", "a", "b"};
        int[] weights = new int[]{30, 10, 20};
        assertArrayEquals(new int[]{1, 2, 0}, Arrays.sortPerm(weights));
        Arrays.sort(words, weights);
        assertArrayEquals(new String[]{"a", "b", "c"}, words);
    }

    @Test
    public void testNumberUtils() {
        assertFalse(NumberUtils.isPerfectSquare(-4));
        assertTrue(NumberUtils.isPerfectSquare(0));
        assertTrue(NumberUtils.isPerfectSquare(1));
        assertTrue(NumberUtils.isPerfectSquare(4));
        assertTrue(NumberUtils.isPerfectSquare(144));
        assertFalse(NumberUtils.isPerfectSquare(2));
        assertFalse(NumberUtils.isPerfectSquare(15));
        assertFalse(NumberUtils.isPerfectSquare(1000));
        // >= 410881 branch
        assertTrue(NumberUtils.isPerfectSquare(1_000_000));
        assertFalse(NumberUtils.isPerfectSquare(1_000_001));
        assertFalse(NumberUtils.isPerfectSquare(410889));

        assertTrue(NumberUtils.negativeProduct(-2, 3));
        assertFalse(NumberUtils.negativeProduct(0, 3));
        assertTrue(NumberUtils.positiveProduct(-2, -3));
        assertTrue(NumberUtils.positiveProduct(2, 3));

        assertEquals(3, NumberUtils.ceilDiv(7, 3));
        assertEquals(-2, NumberUtils.ceilDiv(-7, 3));
        assertEquals(2, NumberUtils.floorDiv(7, 3));
        assertEquals(-3, NumberUtils.floorDiv(-7, 3));
        assertEquals(-2, NumberUtils.minCeilDiv(10, -4, 3, 5));
        assertEquals(3, NumberUtils.maxFloorDiv(10, -4, 3, 5));

        assertFalse(NumberUtils.overFlowMul(0, Integer.MAX_VALUE));
        assertFalse(NumberUtils.overFlowMul(10, 20));
        assertTrue(NumberUtils.overFlowMul(Integer.MAX_VALUE, 2));

        PrintStream prevOut = System.out;
        try {
            System.setOut(new PrintStream(OutputStream.nullOutputStream()));
            assertEquals(200, NumberUtils.safeMul(10, 20));
            assertEquals(Integer.MAX_VALUE, NumberUtils.safeMul(Integer.MAX_VALUE, 2));
            assertEquals(Integer.MIN_VALUE, NumberUtils.safeMul(Integer.MAX_VALUE, -2));
        } finally {
            System.setOut(prevOut);
        }
    }

    @Test
    public void testInputReader() throws Exception {
        assertThrows(RuntimeException.class, () -> new InputReader(tempDir.resolve("missing.txt").toString()));

        Path file = tempDir.resolve("sample.txt");
        Files.writeString(file, """
                42
                3.5

                1 2
                3 4
                1.5 2.5
                3.5 4.5
                10 20 30
                skip this line
                hello world
                """);

        InputReader reader = new InputReader(file.toString());
        assertEquals(42, reader.getInt());
        assertEquals(3.5, reader.getDouble(), 1e-9);
        assertArrayEquals(new int[][]{{1, 2}, {3, 4}}, reader.getIntMatrix(2, 2));
        double[][] dm = reader.getDoubleMatrix(2, 2);
        assertEquals(1.5, dm[0][0], 1e-9);
        assertEquals(4.5, dm[1][1], 1e-9);
        assertArrayEquals(new Integer[]{10, 20, 30}, reader.getIntLine());
        reader.skipLine(); // loads "skip this line" into tokenizer
        assertEquals("skip", reader.getString());
        reader.skipLine(); // discards rest of "skip this line" and loads "hello world"
        assertEquals("hello", reader.getString());
        assertEquals("world", reader.getString());
        assertThrows(RuntimeException.class, reader::getInt);
        assertThrows(RuntimeException.class, reader::getDouble);
        assertThrows(RuntimeException.class, reader::getIntLine);
        assertThrows(RuntimeException.class, reader::skipLine);
        assertThrows(RuntimeException.class, reader::getString);
    }

    @Test
    public void testTimeItPQueueAndTreeErrors() {
        TimeIt.TimeItResult<Integer> r = TimeIt.run(() -> 1 + 2);
        assertEquals(3, r.retval());
        assertTrue(r.timeInNanoSecs() >= 0);
        assertTrue(TimeIt.run(() -> {}) >= 0);
        assertTrue(TimeIt.milliSeconds(() -> {}) >= 0);
        assertTrue(TimeIt.nanoSeconds(() -> {}) >= 0);

        PQueue<String> pq = new PQueue<>(3);
        assertTrue(pq.isEmpty());
        assertNull(pq.poll());
        pq.add("low", 2);
        pq.add("high", 0);
        pq.add("mid", 1);
        assertEquals(3, pq.size());
        assertEquals("high", pq.poll());
        assertEquals("mid", pq.poll());
        assertEquals("low", pq.poll());
        assertTrue(pq.isEmpty());
        pq.add("x", 1);
        pq.clear();
        assertTrue(pq.isEmpty());

        Tree tree = new Tree(0);
        assertThrows(IllegalArgumentException.class, () -> tree.createNode(1, 999, Tree.NodeType.INNER));
        assertThrows(IllegalArgumentException.class, () -> tree.createNode(1, 999, Tree.NodeType.INNER, "a", "b"));
        tree.createNode(1, 0, Tree.NodeType.SKIP, "skip", "e1");
        tree.createNode(2, 0, Tree.NodeType.SOLUTION, "sol", "e2");
        tree.createNode(3, 0, Tree.NodeType.FAIL, "fail", "e3");
        assertNotNull(tree.root().toString());
        String tikz = tree.root().design().toTikz(1.0, 1.0, 2.0, 4.0);
        assertTrue(tikz.contains("skip"));
    }
}
