package com.example.navigation.reduced;

import com.example.graph.Graph;
import com.example.navigation.NavVertex;

import java.util.Set;

/**
 * The reduced navigation graph of USEI12 and the shortest-distance matrix between its vertices.
 *
 * <p>It is built once by {@link NavigationReducer} when the network is loaded and kept in memory while the
 * network does not change (AC7).</p>
 */
public final class ReducedNavigationGraph {

    /**
     * Creates the reduced graph. Built by {@link NavigationReducer}.
     */
    ReducedNavigationGraph() {
        // fields are added in #365 and #366
    }

    /**
     * The reduced graph: only the relevant vertices, each edge a real path of the detailed graph (AC1, AC4).
     *
     * @return an undirected graph of the ESINF lessons
     */
    public Graph<NavVertex, ReducedEdge> graph() {
        throw new UnsupportedOperationException("USEI12 in progress: implemented in #365");
    }

    /**
     * The relevant vertices kept in the reduced graph (AC2).
     *
     * @return the vertices, also those with no link
     */
    public Set<NavVertex> relevantVertices() {
        throw new UnsupportedOperationException("USEI12 in progress: implemented in #365");
    }

    /**
     * Shortest distance between two vertices of the reduced graph, read from the matrix (AC6).
     *
     * @param from one vertex of the reduced graph
     * @param to   the other vertex
     * @return the distance in metres; 0 from a vertex to itself; {@link Double#POSITIVE_INFINITY} when they are
     * not connected
     * @throws IllegalArgumentException if a vertex is not in the reduced graph
     */
    public double distance(NavVertex from, NavVertex to) {
        throw new UnsupportedOperationException("USEI12 in progress: implemented in #366");
    }

    /**
     * Sizes of both graphs and the reduction in vertices (AC8).
     *
     * @return the report
     */
    public ReductionReport report() {
        throw new UnsupportedOperationException("USEI12 in progress: implemented in #366");
    }
}
