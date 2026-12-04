package com.example.navigation.cable;

import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

/**
 * Plans the cable trays of USEI14: the existing segments that keep every part of the navigation graph connected
 * with the least total length (minimum spanning forest, Kruskal with Union-Find).
 */
public final class CablePlanner {

    /** Message when there is no graph (D10). */
    public static final String NOT_LOADED = "Load the navigation graph first.";

    /** Message when the graph is directed: a spanning tree is only defined for an undirected graph. */
    static final String DIRECTED = "The cable plan needs an undirected graph.";

    private CablePlanner() {
    }

    /**
     * Minimum spanning forest of the graph (AC1 to AC3). The graph is not changed.
     *
     * @param graph the navigation graph of USEI11 (reference or original)
     * @return one minimum spanning tree per connected part
     * @throws IllegalArgumentException if the graph is null or directed
     */
    public static CablePlan plan(Graph<NavVertex, NavEdge> graph) {
        throw new UnsupportedOperationException("Implemented in #382");
    }
}
