package com.example.navigation.cleaning;

import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

import java.util.List;

/**
 * The map of one space (USEI16, A1, D2), as given by {@code NavigationGraph.internalMapOf}, with the checks of
 * an Eulerian circuit (D3).
 */
public final class SpaceMesh {

    private final Graph<NavVertex, NavEdge> graph;

    private SpaceMesh(Graph<NavVertex, NavEdge> graph) {
        this.graph = graph;
    }

    /** Wraps the map of a space; the map is not changed. Complexity: O(1). */
    public static SpaceMesh of(Graph<NavVertex, NavEdge> map) {
        return new SpaceMesh(map);
    }

    /** Returns the map of the space. Complexity: O(1). */
    public Graph<NavVertex, NavEdge> graph() {
        return graph;
    }

    /** Returns each segment of the map once, ordered by edge id. Complexity: O(V + E log E). */
    public List<NavEdge> edges() {
        throw new UnsupportedOperationException("Implemented in #398");
    }

    /** Returns the vertices with an odd number of segments, ordered by id. Complexity: O(V log V). */
    public List<NavVertex> oddVertices() {
        throw new UnsupportedOperationException("Implemented in #398");
    }

    /** Tells if every vertex with a segment is reached from the others (vertices without segments are ignored). Complexity: O(V + E). */
    public boolean isConnected() {
        throw new UnsupportedOperationException("Implemented in #398");
    }

    /** Tells if the map has a closed tour that uses each segment once: connected and no odd vertex. Complexity: O(V + E). */
    public boolean isEulerian() {
        throw new UnsupportedOperationException("Implemented in #398");
    }
}
