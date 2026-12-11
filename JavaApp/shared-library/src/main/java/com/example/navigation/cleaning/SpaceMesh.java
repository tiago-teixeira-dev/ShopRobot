package com.example.navigation.cleaning;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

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
        // The undirected graph of the lessons keeps each segment in both directions.
        Map<Integer, NavEdge> byId = new TreeMap<>();
        for (Edge<NavVertex, NavEdge> edge : graph.edges()) {
            byId.put(edge.getWeight().edgeId(), edge.getWeight());
        }
        return new ArrayList<>(byId.values());
    }

    /** Returns the vertices with an odd number of segments, ordered by id. Complexity: O(V log V). */
    public List<NavVertex> oddVertices() {
        List<NavVertex> odd = new ArrayList<>();
        for (NavVertex vertex : graph.vertices()) {
            if (graph.outDegree(vertex) % 2 == 1) {
                odd.add(vertex);
            }
        }
        odd.sort(Comparator.comparingInt(NavVertex::id));
        return odd;
    }

    /** Tells if every vertex with a segment is reached from the others (vertices without segments are ignored). Complexity: O(V + E). */
    public boolean isConnected() {
        List<NavVertex> withSegments = new ArrayList<>();
        for (NavVertex vertex : graph.vertices()) {
            if (graph.outDegree(vertex) > 0) {
                withSegments.add(vertex);
            }
        }
        if (withSegments.isEmpty()) {
            return false;
        }
        Set<NavVertex> reached = new HashSet<>();
        Deque<NavVertex> queue = new ArrayDeque<>();
        reached.add(withSegments.get(0));
        queue.add(withSegments.get(0));
        while (!queue.isEmpty()) {
            for (NavVertex next : graph.adjVertices(queue.poll())) {
                if (reached.add(next)) {
                    queue.add(next);
                }
            }
        }
        return reached.size() == withSegments.size();
    }

    /** Tells if the map has a closed tour that uses each segment once: connected and no odd vertex. Complexity: O(V + E). */
    public boolean isEulerian() {
        return isConnected() && oddVertices().isEmpty();
    }
}
