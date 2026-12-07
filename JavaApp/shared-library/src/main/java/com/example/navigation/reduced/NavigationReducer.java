package com.example.navigation.reduced;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.navigation.EdgeKind;
import com.example.navigation.NavEdge;
import com.example.navigation.NavLocation;
import com.example.navigation.NavSpace;
import com.example.navigation.NavVertex;
import com.example.navigation.NavigationGraph;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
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
     * <p>A vertex connects spaces when it belongs to two or more spaces ({@code vertex_spaces.csv}: the statement
     * calls them shared vertices) or when it is an end of a segment between two spaces or two levels.</p>
     *
     * <p>Complexity: O(L + S x V_s + E), with L the locations, S the spaces, V_s the vertices of a space and E the
     * edges of the reference graph; each one is looked at once, and the sets and maps are hash based (O(1)).</p>
     *
     * @return the vertices of the reference graph that are an entrance, a robot station, a delivery spot, or that
     * connect two spaces or two levels
     */
    public static Set<NavVertex> relevantVertices(NavigationGraph navigation) {
        Graph<NavVertex, NavEdge> reference = navigation.referenceGraph();
        Set<NavVertex> relevant = new HashSet<>();

        // 1. entrances (main or not), robot stations and delivery spots of the reference graph
        for (NavLocation location : navigation.locations()) {
            NavVertex vertex = navigation.vertex(location.vertexId());
            if (vertex != null && reference.validVertex(vertex)) {
                relevant.add(vertex);
            }
        }

        // 2. vertices shared by two or more spaces (vertex_spaces.csv)
        Map<NavVertex, Integer> spacesOfVertex = new HashMap<>();
        for (NavSpace space : navigation.spaces()) {
            for (NavVertex vertex : navigation.verticesOf(space.id())) {
                spacesOfVertex.merge(vertex, 1, Integer::sum);
            }
        }
        spacesOfVertex.forEach((vertex, spaces) -> {
            if (spaces > 1 && reference.validVertex(vertex)) {
                relevant.add(vertex);
            }
        });

        // 3. both ends of a segment between two spaces or between two levels
        for (Edge<NavVertex, NavEdge> edge : reference.edges()) {
            if (edge.getWeight().kind() != EdgeKind.INSIDE_SPACE) {
                relevant.add(edge.getVOrig());
                relevant.add(edge.getVDest());
            }
        }
        return relevant;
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
