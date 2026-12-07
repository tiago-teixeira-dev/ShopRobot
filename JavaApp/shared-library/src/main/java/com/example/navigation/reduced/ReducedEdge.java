package com.example.navigation.reduced;

import com.example.navigation.NavVertex;

import java.util.List;

/**
 * One link of the reduced navigation graph (USEI12): a real path of the detailed graph between two relevant
 * vertices, with its total length (AC4).
 *
 * @param path      the vertices of the detailed graph, from one end of the link to the other, in order (from the
 *                  end with the smaller id; the graph is undirected, so the same path serves both directions)
 * @param distanceM the total length of the path, in metres
 */
public record ReducedEdge(List<NavVertex> path, double distanceM) {

    /**
     * Keeps an unmodifiable copy of the path.
     *
     * @param path      the vertices of the path, in order
     * @param distanceM the total length of the path, in metres
     */
    public ReducedEdge {
        path = List.copyOf(path);
    }

    @Override
    public String toString() {
        return path + " (" + distanceM + " m)";
    }
}
