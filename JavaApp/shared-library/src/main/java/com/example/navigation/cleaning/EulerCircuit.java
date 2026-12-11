package com.example.navigation.cleaning;

import java.util.List;

/**
 * Closed tour that uses every edge use exactly once (USEI16, D6): Hierholzer's algorithm, iterative.
 */
public final class EulerCircuit {

    private EulerCircuit() {
    }

    /**
     * Returns the steps of a closed tour that starts and ends at the start vertex and uses each edge use once;
     * refuses uses with an odd vertex or a start vertex outside them. Complexity: O(E).
     */
    public static List<RouteStep> from(List<EdgeUse> uses, int startVertexId) {
        throw new UnsupportedOperationException("Implemented in #399");
    }
}
