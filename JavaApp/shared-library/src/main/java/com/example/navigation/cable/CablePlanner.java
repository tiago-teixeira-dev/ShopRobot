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
 * Plans the cable trays of USEI14: the existing segments that keep every part of the navigation graph connected
 * with the least total length. The minimum spanning forest itself is {@link Algorithms#kruskal}; this class
 * gives it the order of the segments (D4) and turns the forest into numbered parts (D3, D6).
 */
public final class CablePlanner {

    /** Message when there is no graph (D10). */
    public static final String NOT_LOADED = "Load the navigation graph first.";

    /** Message when the graph is directed: a spanning tree is only defined for an undirected graph. */
    static final String DIRECTED = "The cable plan needs an undirected graph.";

    /**
     * Order of Kruskal (D4): shortest segment first; with the same length, by the smaller and then the larger id
     * of its two vertices. The ids go through min and max, so the order does not depend on which end the
     * {@link NavEdge} lists first.
     */
    static final Comparator<NavEdge> SHORTEST_FIRST = Comparator.comparingDouble(NavEdge::distanceM)
            .thenComparingInt(e -> Math.min(e.vertexA(), e.vertexB()))
            .thenComparingInt(e -> Math.max(e.vertexA(), e.vertexB()));

    private CablePlanner() {
    }

    /**
     * Minimum spanning forest of the graph (AC1 to AC3). The graph is not changed.
     *
     * <p>Complexity: O(E log E + V log V): the sort of the segments in Kruskal dominates, plus the sort of the
     * vertices of each part; memory O(V + E).</p>
     *
     * @param graph the navigation graph of USEI11 (reference or original)
     * @return one minimum spanning tree per connected part, numbered like USEI11
     * @throws IllegalArgumentException if the graph is null or directed
     */
    public static CablePlan plan(Graph<NavVertex, NavEdge> graph) {
        if (graph == null) {
            throw new IllegalArgumentException(NOT_LOADED);
        }
        if (graph.isDirected()) {
            throw new IllegalArgumentException(DIRECTED);
        }

        Graph<NavVertex, NavEdge> forest = Algorithms.kruskal(graph, SHORTEST_FIRST);

        /* A part with the number of connections it had in the graph, used only to number the parts. */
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
     * One part of the forest: its vertices ordered by id and its segments in the order Kruskal took them. The
     * forest keeps each segment in both directions, so it is taken only from its end with the smaller id; sorting
     * with {@link #SHORTEST_FIRST} gives back the order of Kruskal, which took the segments in that order.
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

    /** Connections of a part in the graph, each segment counted once: the same count USEI11 uses to number parts. */
    private static int connections(Graph<NavVertex, NavEdge> graph, List<NavVertex> members) {
        int degrees = 0;
        for (NavVertex vertex : members) {
            degrees += graph.outDegree(vertex);
        }
        return degrees / 2;
    }
}
