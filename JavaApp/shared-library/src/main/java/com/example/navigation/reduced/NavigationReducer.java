package com.example.navigation.reduced;

import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;
import com.example.navigation.NavigationGraph;

import java.util.Collection;
import java.util.Set;

/**
 * Builds the reduced navigation graph of USEI12 from the detailed graph of USEI11.
 *
 * <p>The relevant vertices are the entrances, robot stations, delivery spots and the vertices that connect
 * spaces or levels (AC2). From each relevant vertex, one shortest-path search runs on the detailed graph and
 * stops at the other relevant vertices: each relevant vertex it reaches gives one link, whose path has no other
 * relevant vertex inside. So the reduced graph is built without computing all the shortest distances first
 * (AC5), and it keeps the connections and the shortest distances of the detailed graph (AC3).</p>
 */
public final class NavigationReducer {

    private NavigationReducer() {
    }

    /**
     * Chooses the relevant vertices of the reference graph of USEI11 (AC2).
     *
     * @param navigation the navigation graph of USEI11
     * @return the vertices of the reference graph that are an entrance, a robot station, a delivery spot, or that
     * connect two spaces or two levels
     */
    public static Set<NavVertex> relevantVertices(NavigationGraph navigation) {
        throw new UnsupportedOperationException("USEI12 in progress: implemented in #364");
    }

    /**
     * Builds the reduced graph of the reference graph of USEI11 with its relevant vertices, and its matrix.
     *
     * @param navigation the navigation graph of USEI11
     * @return the reduced graph, the matrix and the report
     */
    public static ReducedNavigationGraph reduce(NavigationGraph navigation) {
        throw new UnsupportedOperationException("USEI12 in progress: implemented in #366");
    }

    /**
     * Builds the reduced graph of a detailed graph, keeping the given vertices, and its matrix.
     *
     * @param detailed the detailed graph (undirected; the weight of each edge is its {@link NavEdge})
     * @param relevant the vertices to keep
     * @return the reduced graph, the matrix and the report
     * @throws IllegalArgumentException if a relevant vertex is not in the detailed graph
     */
    public static ReducedNavigationGraph reduce(Graph<NavVertex, NavEdge> detailed, Collection<NavVertex> relevant) {
        throw new UnsupportedOperationException("USEI12 in progress: implemented in #365");
    }
}
