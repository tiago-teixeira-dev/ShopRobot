package com.example.navigation.reduced;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.graph.map.MapGraph;
import com.example.navigation.EdgeKind;
import com.example.navigation.NavEdge;
import com.example.navigation.NavLocation;
import com.example.navigation.NavSpace;
import com.example.navigation.NavVertex;
import com.example.navigation.NavigationGraph;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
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
        Set<NavVertex> kept = new HashSet<>(relevant);
        for (NavVertex vertex : kept) {
            if (!detailed.validVertex(vertex)) {
                throw new IllegalArgumentException("The relevant vertex " + vertex + " is not in the detailed graph.");
            }
        }

        // by id, so the same files always give the same links (the path goes from the smaller id to the larger)
        List<NavVertex> ordered = new ArrayList<>(kept);
        ordered.sort(Comparator.comparingInt(NavVertex::id));

        Graph<NavVertex, ReducedEdge> reduced = new MapGraph<>(false);
        for (NavVertex vertex : ordered) {
            reduced.addVertex(vertex);
        }
        for (NavVertex start : ordered) {
            linksFrom(detailed, kept, start, reduced);
        }
        return new ReducedNavigationGraph(reduced, kept);
    }

    /**
     * One bounded shortest-path search (Dijkstra) from a relevant vertex: it does not go past the other relevant
     * vertices, so it only finds the paths that have no relevant vertex inside (AC5). Each relevant vertex it
     * reaches gives one link with the real path and its length (AC4). A link found before, from the other end,
     * is not added again ({@link MapGraph#addEdge} keeps the first one).
     *
     * <p>Complexity: O(E_r log V_r), with V_r and E_r the vertices and edges reached before the search is
     * stopped by the relevant vertices; in the worst case (no other relevant vertex on the way) O(E log V).</p>
     *
     * @param detailed the detailed graph
     * @param relevant the relevant vertices
     * @param start    the relevant vertex where the search starts
     * @param reduced  the reduced graph where the links are added
     */
    private static void linksFrom(Graph<NavVertex, NavEdge> detailed, Set<NavVertex> relevant, NavVertex start,
                                  Graph<NavVertex, ReducedEdge> reduced) {
        Map<NavVertex, Double> distance = new HashMap<>();
        Map<NavVertex, NavVertex> previous = new HashMap<>();
        Set<NavVertex> done = new HashSet<>();
        PriorityQueue<Reached> queue = new PriorityQueue<>(Comparator.comparingDouble(Reached::distanceM));

        distance.put(start, 0.0);
        queue.add(new Reached(start, 0.0));
        while (!queue.isEmpty()) {
            Reached next = queue.poll();
            NavVertex vertex = next.vertex();
            if (!done.add(vertex)) {
                continue;                              // an older, longer entry of a vertex already done
            }
            if (!vertex.equals(start) && relevant.contains(vertex)) {
                reduced.addEdge(start, vertex, new ReducedEdge(pathTo(previous, start, vertex), next.distanceM()));
                continue;                              // bounded: the search does not go past a relevant vertex
            }
            for (Edge<NavVertex, NavEdge> edge : detailed.outgoingEdges(vertex)) {
                NavVertex neighbour = edge.getVDest();
                double length = next.distanceM() + edge.getWeight().distanceM();
                if (!done.contains(neighbour) && length < distance.getOrDefault(neighbour, Double.POSITIVE_INFINITY)) {
                    distance.put(neighbour, length);
                    previous.put(neighbour, vertex);
                    queue.add(new Reached(neighbour, length));
                }
            }
        }
    }

    /**
     * Rebuilds the path of a search, from its start to a vertex it reached.
     *
     * @param previous the vertex before each reached vertex
     * @param start    the start of the search
     * @param end      the reached vertex
     * @return the vertices of the path, from start to end
     */
    private static List<NavVertex> pathTo(Map<NavVertex, NavVertex> previous, NavVertex start, NavVertex end) {
        LinkedList<NavVertex> path = new LinkedList<>();
        for (NavVertex vertex = end; !vertex.equals(start); vertex = previous.get(vertex)) {
            path.addFirst(vertex);
        }
        path.addFirst(start);
        return path;
    }

    /**
     * A vertex reached by the search, with its distance from the start.
     *
     * @param vertex    the vertex
     * @param distanceM the distance in metres
     */
    private record Reached(NavVertex vertex, double distanceM) {
    }
}
