package com.example.navigation.cable;

import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

import java.util.List;

/**
 * One connected part of the navigation graph with its cable (USEI14, AC3): a minimum spanning tree of the part.
 *
 * @param vertices the vertices of the part, ordered by id
 * @param segments the chosen segments of the part, in the order Kruskal took them (shortest first)
 */
public record CablePart(List<NavVertex> vertices, List<NavEdge> segments) {

    public CablePart {
        vertices = List.copyOf(vertices);
        segments = List.copyOf(segments);
    }

    /** Length of cable of the part, in metres: the sum of the lengths of its segments (0 for a lone vertex). */
    public double lengthM() {
        double total = 0;
        for (NavEdge segment : segments) {
            total += segment.distanceM();
        }
        return total;
    }
}
