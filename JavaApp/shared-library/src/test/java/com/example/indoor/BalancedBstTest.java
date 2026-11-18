package com.example.indoor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the generic balanced tree {@link BalancedBst} used by the name and type trees (USEI07).
 *
 * <p>Written first (TDD, #171), before the tree.</p>
 */
class BalancedBstTest {

    /**
     * Builds a tree with the keys 0, 10, 20, ... and the value "v" + key.
     *
     * @param n number of keys
     * @return the tree
     */
    private static BalancedBst<Integer, String> tree(int n) {
        SortedMap<Integer, String> entries = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            entries.put(i * 10, "v" + (i * 10));
        }
        return BalancedBst.build(entries);
    }

    /** Smallest possible height of a binary tree with n nodes: ceil(log2(n + 1)). */
    private static int minimumHeight(int n) {
        return 32 - Integer.numberOfLeadingZeros(n);
    }

    @Test
    @DisplayName("get finds the value of every key")
    void getFindsEveryKey() {
        BalancedBst<Integer, String> tree = tree(100);

        for (int i = 0; i < 100; i++) {
            assertEquals(Optional.of("v" + (i * 10)), tree.get(i * 10));
        }
    }

    @Test
    @DisplayName("get returns empty for a key that is not in the tree")
    void getReturnsEmptyForMissingKey() {
        BalancedBst<Integer, String> tree = tree(10);

        assertTrue(tree.get(5).isEmpty());
        assertTrue(tree.get(-10).isEmpty());
        assertTrue(tree.get(1000).isEmpty());
    }

    @Test
    @DisplayName("range includes both limits")
    void rangeIncludesBothLimits() {
        BalancedBst<Integer, String> tree = tree(10);

        assertEquals(List.of("v20", "v30", "v40"), tree.range(20, 40));
    }

    @Test
    @DisplayName("range returns the values in key order, also with limits that are not keys")
    void rangeReturnsKeysInOrder() {
        BalancedBst<Integer, String> tree = tree(100);

        List<String> expected = new ArrayList<>();
        for (int key = 260; key <= 740; key += 10) {
            expected.add("v" + key);
        }
        assertEquals(expected, tree.range(255, 745));
    }

    @Test
    @DisplayName("range outside the keys, or with the first limit after the second, is empty")
    void rangeOutsideIsEmpty() {
        BalancedBst<Integer, String> tree = tree(10);

        assertTrue(tree.range(1000, 2000).isEmpty());
        assertTrue(tree.range(1, 9).isEmpty());
        assertTrue(tree.range(40, 20).isEmpty());
    }

    @Test
    @DisplayName("the tree is balanced, with the minimum height, for any size")
    void isBalancedForAnySize() {
        for (int n : new int[] {0, 1, 2, 3, 7, 8, 100}) {
            BalancedBst<Integer, String> tree = tree(n);

            assertEquals(n, tree.size());
            assertTrue(tree.isBalanced());
            assertEquals(minimumHeight(n), tree.height());
            assertEquals(tree.range(Integer.MIN_VALUE, Integer.MAX_VALUE), tree.inOrder());
        }
    }

    @Test
    @DisplayName("an empty tree has height 0 and finds nothing")
    void emptyTreeHasHeightZero() {
        BalancedBst<Integer, String> tree = tree(0);

        assertEquals(0, tree.height());
        assertTrue(tree.get(0).isEmpty());
        assertTrue(tree.inOrder().isEmpty());
    }
}