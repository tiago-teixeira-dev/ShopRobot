package com.example.indoor;

import java.util.List;

/** Balanced BST with the number of each amenity and shop type on each floor (USEI08). */
public class FloorCountTree {

    /** Counts every amenity and shop type of every floor of the places of USEI06 (AC1, AC2). */
    public static FloorCountTree from(IndoorFeatureTree places) {
        throw new UnsupportedOperationException("USEI08: done in #179 and #180");
    }

    /** Number of establishments of that type on that floor, or 0 (AC3). */
    public int countOf(double level, String category, String type) {
        throw new UnsupportedOperationException("USEI08: done in #181");
    }

    /** All the counts of one floor, by category and type (AC4). */
    public List<FloorCount> floorReport(double level) {
        throw new UnsupportedOperationException("USEI08: done in #181");
    }

    /** Total of one category on one floor (AC4). */
    public int categoryTotal(double level, String category) {
        throw new UnsupportedOperationException("USEI08: done in #181");
    }

    /** All the counts by floor (highest first), category and type (AC5). */
    public List<FloorCount> inOrder() {
        throw new UnsupportedOperationException("USEI08: done in #181");
    }

    /** @return the number of counts in the tree */
    public int size() {
        throw new UnsupportedOperationException("USEI08: done in #180");
    }

    /** @return true if, at every node, the two subtrees differ in height by at most one */
    public boolean isBalanced() {
        throw new UnsupportedOperationException("USEI08: done in #180");
    }
}
