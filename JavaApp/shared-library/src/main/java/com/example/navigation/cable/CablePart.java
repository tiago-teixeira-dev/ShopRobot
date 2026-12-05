package com.example.navigation.cable;

import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;

import java.util.List;

/**
 * One connected part of the navigation graph with its minimum spanning tree (USEI14, AC3).
 */
public record CablePart(List<NavVertex> vertices, List<NavEdge> segments) {

    public CablePart {
        vertices = List.copyOf(vertices);
        segments = List.copyOf(segments);
    }

    /** Returns the length of cable of the part in metres (0 for a lone vertex). Complexity: O(s), s segments. */
    public double lengthM() {
        double total = 0;
        for (NavEdge segment : segments) {
            total += segment.distanceM();
        }
        return total;
    }
}
