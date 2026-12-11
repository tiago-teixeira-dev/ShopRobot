package com.example.navigation.cleaning;

import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Makes the map of a space Eulerian (USEI16, D5): pairs the odd vertices, the closest pair first, and adds a copy
 * of every segment of the shortest path between the two vertices of each pair.
 */
public final class Eulerizer {

    private Eulerizer() {
    }

    /** A possible pair of odd vertices and the length of the shortest path between them. */
    private record Pair(NavVertex a, NavVertex b, double distance) {
    }

    /**
     * Returns every segment of the map once, plus the repeated copies that make every vertex even; refuses a
     * map that is not connected. Complexity: O(k (V + E) log V + k^2 log k), k odd vertices.
     */
    public static List<EdgeUse> eulerize(SpaceMesh mesh) {
        if (!mesh.isConnected()) {
            throw new IllegalArgumentException("the map is not connected");
        }
        List<EdgeUse> uses = new ArrayList<>();
        for (NavEdge edge : mesh.edges()) {
            uses.add(new EdgeUse(edge, false));
        }
        List<NavVertex> odd = mesh.oddVertices();
        Map<NavVertex, ShortestPaths> pathsFrom = new HashMap<>();
        for (NavVertex vertex : odd) {
            pathsFrom.put(vertex, ShortestPaths.from(mesh.graph(), vertex));
        }
        Set<NavVertex> paired = new HashSet<>();
        for (Pair pair : pairsByDistance(odd, pathsFrom)) {
            if (paired.contains(pair.a()) || paired.contains(pair.b())) {
                continue;
            }
            paired.add(pair.a());
            paired.add(pair.b());
            for (RouteStep step : pathsFrom.get(pair.a()).stepsTo(pair.b(), true)) {
                uses.add(new EdgeUse(step.edge(), true));
            }
        }
        return uses;
    }

    /** Returns every pair of odd vertices, the closest first (ties: smaller ids first). Complexity: O(k^2 log k). */
    private static List<Pair> pairsByDistance(List<NavVertex> odd, Map<NavVertex, ShortestPaths> pathsFrom) {
        List<Pair> pairs = new ArrayList<>();
        for (int i = 0; i < odd.size(); i++) {
            for (int j = i + 1; j < odd.size(); j++) {
                pairs.add(new Pair(odd.get(i), odd.get(j), pathsFrom.get(odd.get(i)).distanceTo(odd.get(j))));
            }
        }
        pairs.sort(Comparator.comparingDouble(Pair::distance)
                .thenComparingInt(p -> p.a().id()).thenComparingInt(p -> p.b().id()));
        return pairs;
    }
}
