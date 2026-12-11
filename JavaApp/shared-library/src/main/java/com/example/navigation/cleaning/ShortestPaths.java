package com.example.navigation.cleaning;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Shortest paths from one vertex (USEI16, D1, D11): Dijkstra with a {@code PriorityQueue} and hash maps on a graph
 * of the lessons, because {@code Algorithms.shortestPath} of the lessons is not implemented yet.
 */
final class ShortestPaths {

    private final NavVertex source;
    private final Map<NavVertex, Double> distance = new HashMap<>();
    private final Map<NavVertex, Edge<NavVertex, NavEdge>> previous = new HashMap<>();

    private ShortestPaths(NavVertex source) {
        this.source = source;
    }

    /** One item of the queue: a vertex and the distance found to it. */
    private record Item(NavVertex vertex, double distance) {
    }

    /** Runs Dijkstra from the source; a source outside the graph reaches nothing. Complexity: O((V + E) log V). */
    static ShortestPaths from(Graph<NavVertex, NavEdge> graph, NavVertex source) {
        ShortestPaths paths = new ShortestPaths(source);
        if (source == null || !graph.validVertex(source)) {
            return paths;
        }
        PriorityQueue<Item> queue = new PriorityQueue<>(
                Comparator.comparingDouble(Item::distance).thenComparingInt(item -> item.vertex().id()));
        Set<NavVertex> done = new HashSet<>();
        paths.distance.put(source, 0.0);
        queue.add(new Item(source, 0.0));
        while (!queue.isEmpty()) {
            Item item = queue.poll();
            if (!done.add(item.vertex())) {
                continue;
            }
            for (Edge<NavVertex, NavEdge> edge : graph.outgoingEdges(item.vertex())) {
                NavVertex next = edge.getVDest();
                double newDistance = item.distance() + edge.getWeight().distanceM();
                if (newDistance < paths.distanceTo(next)) {
                    paths.distance.put(next, newDistance);
                    paths.previous.put(next, edge);
                    queue.add(new Item(next, newDistance));
                }
            }
        }
        return paths;
    }

    /** Tells if the vertex is reached from the source. Complexity: O(1). */
    boolean reaches(NavVertex vertex) {
        return distance.containsKey(vertex);
    }

    /** Returns the length of the shortest path to the vertex, or infinity if it is not reached. Complexity: O(1). */
    double distanceTo(NavVertex vertex) {
        return distance.getOrDefault(vertex, Double.POSITIVE_INFINITY);
    }

    /** Returns the steps of the shortest path from the source to the target; refuses a target not reached. Complexity: O(V). */
    List<RouteStep> stepsTo(NavVertex target, boolean repeated) {
        if (!reaches(target)) {
            throw new IllegalArgumentException("vertex " + (target == null ? null : target.id()) + " is not reached");
        }
        List<RouteStep> steps = new ArrayList<>();
        NavVertex current = target;
        while (!current.equals(source)) {
            Edge<NavVertex, NavEdge> edge = previous.get(current);
            steps.add(new RouteStep(edge.getVOrig().id(), current.id(), edge.getWeight(), repeated));
            current = edge.getVOrig();
        }
        Collections.reverse(steps);
        return steps;
    }
}
