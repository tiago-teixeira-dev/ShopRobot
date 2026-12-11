package com.example.navigation.cleaning;

import java.util.List;

/**
 * Makes the map of a space Eulerian (USEI16, D5): pairs the odd vertices, the closest pair first, and adds a copy
 * of every segment of the shortest path between the two vertices of each pair.
 */
public final class Eulerizer {

    private Eulerizer() {
    }

    /**
     * Returns every segment of the map once, plus the repeated copies that make every vertex even; refuses a
     * map that is not connected. Complexity: O(k (V + E) log V + k^2 log k), k odd vertices.
     */
    public static List<EdgeUse> eulerize(SpaceMesh mesh) {
        throw new UnsupportedOperationException("Implemented in #398");
    }
}
