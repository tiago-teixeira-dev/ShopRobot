package com.example.indoor;

import java.util.List;

/**
 * Balanced 3D tree (KD-Tree, axes x, y, z) of the establishments of the shopping location (USEI09).
 */
public class IndoorKdTree {

    /**
     * Builds a balanced tree with one point per establishment and per level.
     *
     * @param places     the places read from the map; only establishments are indexed
     * @param projection the conversion of longitude and latitude to metres
     * @return the tree
     */
    public static IndoorKdTree build(List<IndoorFeature> places, LocalProjection projection) {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#187)");
    }

    /** @return the number of points in the tree */
    public int size() {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#187)");
    }

    /** @return the height of the tree: 0 when empty, 1 with a single point */
    public int height() {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#187)");
    }

    /** @return true if, at every node, the heights of the two subtrees differ by at most one */
    public boolean isBalanced() {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#187)");
    }

    /**
     * Finds the points inside a box, limits included.
     *
     * @param min lowest x, y and z of the box, in metres
     * @param max highest x, y and z of the box, in metres
     * @return the points inside the box
     */
    public List<IndoorPoint> inRegion(double[] min, double[] max) {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#188)");
    }

    /** @return the number of nodes visited by the last region search */
    int visitedNodes() {
        throw new UnsupportedOperationException("Not implemented yet: USEI09 (#188)");
    }
}
