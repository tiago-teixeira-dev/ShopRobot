package com.example.navigation.cable;

import com.example.graph.Algorithms;
import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Cable plan of USEI14: the existing segments that keep every part of the navigation graph connected with the
 * least total length (minimum spanning forest).
 */
public final class CablePlanner {

    public static final String NOT_LOADED = "Load the navigation graph first.";
    static final String DIRECTED = "The cable plan needs an undirected graph.";

    /** Order of Kruskal (D4): shortest segment first, then the smaller and the larger vertex id. Complexity: O(1). */
    static final Comparator<NavEdge> SHORTEST_FIRST = Comparator.comparingDouble(NavEdge::distanceM)
            .thenComparingInt(e -> Math.min(e.vertexA(), e.vertexB()))
            .thenComparingInt(e -> Math.max(e.vertexA(), e.vertexB()));

    private CablePlanner() {
    }

    /**
     * Returns one minimum spanning tree per connected part of the graph (Kruskal), with the parts numbered like
     * USEI11; refuses a null or directed graph and does not change the graph. Complexity: O(E log E + V log V).
     */
    public static CablePlan plan(Graph<NavVertex, NavEdge> graph) {
        if (graph == null) {
            throw new IllegalArgumentException(NOT_LOADED);
        }
        if (graph.isDirected()) {
            throw new IllegalArgumentException(DIRECTED);
        }

        Graph<NavVertex, NavEdge> forest = Algorithms.kruskal(graph, SHORTEST_FIRST);

        record Numbered(CablePart part, int connections) {
        }
        List<Numbered> numbered = new ArrayList<>();
        for (List<NavVertex> members : Algorithms.connectedComponents(forest)) {
            numbered.add(new Numbered(part(forest, members), connections(graph, members)));
        }
        numbered.sort(Comparator.<Numbered>comparingInt(n -> -n.part().vertices().size())
                .thenComparingInt(n -> -n.connections())
                .thenComparingInt(n -> n.part().vertices().get(0).id()));

        List<CablePart> parts = new ArrayList<>(numbered.size());
        for (Numbered n : numbered) {
            parts.add(n.part());
        }
        return new CablePlan(parts);
    }

    /**
     * Builds one part of the forest: its vertices ordered by id and each of its segments once, in the order
     * Kruskal took them. Complexity: O(v log v) for a part with v vertices.
     */
    private static CablePart part(Graph<NavVertex, NavEdge> forest, List<NavVertex> members) {
        List<NavVertex> vertices = new ArrayList<>(members);
        vertices.sort(Comparator.comparingInt(NavVertex::id));
        List<NavEdge> segments = new ArrayList<>(Math.max(0, members.size() - 1));
        for (NavVertex vertex : vertices) {
            for (Edge<NavVertex, NavEdge> edge : forest.outgoingEdges(vertex)) {
                if (vertex.id() < edge.getVDest().id()) {
                    segments.add(edge.getWeight());
                }
            }
        }
        segments.sort(SHORTEST_FIRST);
        return new CablePart(vertices, segments);
    }

    /**
     * Counts the segments of a part in the original graph, each once, as USEI11 does to number the parts.
     * Complexity: O(v) for a part with v vertices.
     */
    private static int connections(Graph<NavVertex, NavEdge> graph, List<NavVertex> members) {
        int degrees = 0;
        for (NavVertex vertex : members) {
            degrees += graph.outDegree(vertex);
        }
        return degrees / 2;
    }
}
