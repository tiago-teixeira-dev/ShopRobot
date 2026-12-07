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
import java.util.Arrays;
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
     * <p>As answered in the forum ("Relevant vertices in USEI12", 02/12), they are the union of: every vertex of
     * {@code locations.csv} (entrances, main entrances, robot stations and delivery spots); every vertex of two or
     * more spaces in {@code vertex_spaces.csv} (the shared vertices, which link adjacent spaces); and both ends of
     * every vertical edge (between levels). Only the vertices of the reference graph count.</p>
     *
     * <p>Complexity: O(L + S x V_s + E), with L the locations, S the spaces, V_s the vertices of a space and E the
     * edges of the reference graph; each one is looked at once, and the sets and maps are hash based (O(1)).</p>
     *
     * @param navigation the navigation graph of USEI11
     * @return the vertices of the reference graph that are a location, a shared vertex or an end of a vertical edge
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

        // 3. both ends of a vertical edge (between two levels)
        for (Edge<NavVertex, NavEdge> edge : reference.edges()) {
            if (edge.getWeight().kind() == EdgeKind.BETWEEN_LEVELS) {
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
        return reduce(navigation.referenceGraph(), relevantVertices(navigation));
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
        Graph<NavVertex, ReducedEdge> reduced = reducedGraph(detailed, relevant);
        return withMatrix(detailed, reduced);
    }

    /**
     * First step of {@link #reduce(Graph, Collection)}: the reduced graph alone, with one bounded search from each
     * relevant vertex (AC1, AC4, AC5). Package-private so that the empirical study can time each step.
     *
     * @param detailed the detailed graph
     * @param relevant the vertices to keep
     * @return the reduced graph, its vertices added in the order of their ids
     * @throws IllegalArgumentException if a relevant vertex is not in the detailed graph
     */
    static Graph<NavVertex, ReducedEdge> reducedGraph(Graph<NavVertex, NavEdge> detailed,
                                                      Collection<NavVertex> relevant) {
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
        return reduced;
    }

    /**
     * Second step of {@link #reduce(Graph, Collection)}: the distance matrix of the reduced graph, only after the
     * graph is built (AC6), and the report (AC8). Package-private so that the empirical study can time each step.
     *
     * @param detailed the detailed graph (for the report)
     * @param reduced  the reduced graph of {@link #reducedGraph}
     * @return the reduced graph with its matrix and report
     */
    static ReducedNavigationGraph withMatrix(Graph<NavVertex, NavEdge> detailed,
                                             Graph<NavVertex, ReducedEdge> reduced) {
        List<NavVertex> ordered = reduced.vertices();
        Map<NavVertex, Integer> index = new HashMap<>();
        for (int i = 0; i < ordered.size(); i++) {
            index.put(ordered.get(i), i);
        }
        double[] upperMatrix = distanceMatrix(reduced, ordered, index);

        ReductionReport report = new ReductionReport(detailed.numVertices(), links(detailed),
                reduced.numVertices(), links(reduced));
        return new ReducedNavigationGraph(reduced, new HashSet<>(ordered), index, upperMatrix, report);
    }

    /**
     * Shortest distances between every pair of vertices of the reduced graph (AC6): one Dijkstra from each vertex.
     *
     * <p>The links are first copied to arrays (the neighbours and the lengths of each vertex, by row), because
     * {@code key()} of the lesson graph looks for the vertex in a list (O(V)) and a Dijkstra asks for it at every
     * step. Floyd-Warshall was not used: O(n^3) is about 10^12 steps for the 10 189 vertices of the Large dataset,
     * while n Dijkstras are O(n x E log n) on a graph with few links per vertex.</p>
     *
     * <p>Complexity: O(n x (E + n) log n) time, with n the vertices and E the links of the reduced graph;
     * O(n^2 / 2) memory for the matrix.</p>
     *
     * @param reduced the reduced graph
     * @param ordered the vertices, in the order of the rows
     * @param index   the row of each vertex
     * @return the cells above the diagonal, row after row
     */
    private static double[] distanceMatrix(Graph<NavVertex, ReducedEdge> reduced, List<NavVertex> ordered,
                                           Map<NavVertex, Integer> index) {
        int n = ordered.size();
        int[][] neighbours = new int[n][];
        double[][] lengths = new double[n][];
        for (int row = 0; row < n; row++) {
            Collection<Edge<NavVertex, ReducedEdge>> out = reduced.outgoingEdges(ordered.get(row));
            neighbours[row] = new int[out.size()];
            lengths[row] = new double[out.size()];
            int k = 0;
            for (Edge<NavVertex, ReducedEdge> link : out) {
                neighbours[row][k] = index.get(link.getVDest());
                lengths[row][k] = link.getWeight().distanceM();
                k++;
            }
        }

        double[] upperMatrix = new double[(int) ((long) n * (n - 1) / 2)];
        double[] distance = new double[n];
        boolean[] done = new boolean[n];
        for (int start = 0; start < n; start++) {
            Arrays.fill(distance, Double.POSITIVE_INFINITY);
            Arrays.fill(done, false);
            distance[start] = 0.0;
            PriorityQueue<Reached> queue = new PriorityQueue<>(Comparator.comparingDouble(Reached::distanceM));
            queue.add(new Reached(start, 0.0));
            while (!queue.isEmpty()) {
                Reached next = queue.poll();
                int row = next.row();
                if (done[row]) {
                    continue;
                }
                done[row] = true;
                for (int k = 0; k < neighbours[row].length; k++) {
                    int other = neighbours[row][k];
                    double length = next.distanceM() + lengths[row][k];
                    if (length < distance[other]) {
                        distance[other] = length;
                        queue.add(new Reached(other, length));
                    }
                }
            }
            for (int column = start + 1; column < n; column++) {
                upperMatrix[(int) ReducedNavigationGraph.cell(start, column, n)] = distance[column];
            }
        }
        return upperMatrix;
    }

    /**
     * Number of links of a graph, counted once for each pair of vertices when it is undirected.
     *
     * @param graph the graph
     * @return the number of links
     */
    private static int links(Graph<NavVertex, ?> graph) {
        return graph.isDirected() ? graph.numEdges() : graph.numEdges() / 2;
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
        PriorityQueue<ReachedVertex> queue =
                new PriorityQueue<>(Comparator.comparingDouble(ReachedVertex::distanceM));

        distance.put(start, 0.0);
        queue.add(new ReachedVertex(start, 0.0));
        while (!queue.isEmpty()) {
            ReachedVertex next = queue.poll();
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
                    queue.add(new ReachedVertex(neighbour, length));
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
    private record ReachedVertex(NavVertex vertex, double distanceM) {
    }

    /**
     * A row of the matrix reached by a Dijkstra on the reduced graph, with its distance from the start.
     *
     * @param row       the row of the vertex
     * @param distanceM the distance in metres
     */
    private record Reached(int row, double distanceM) {
    }
}
