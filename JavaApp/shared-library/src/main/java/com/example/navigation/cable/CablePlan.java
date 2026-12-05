package com.example.navigation.cable;

import com.example.navigation.NavEdge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cable plan of USEI14: one minimum spanning tree per connected part, numbered like USEI11.
 */
public record CablePlan(List<CablePart> parts) {

    public CablePlan {
        parts = List.copyOf(parts);
    }

    /** Returns the number of connected parts (AC3). Complexity: O(1). */
    public int numberOfParts() {
        return parts.size();
    }

    /** Returns every chosen segment, part after part (AC4). Complexity: O(V). */
    public List<NavEdge> segments() {
        List<NavEdge> all = new ArrayList<>();
        for (CablePart part : parts) {
            all.addAll(part.segments());
        }
        return Collections.unmodifiableList(all);
    }

    /** Returns the total length of cable in metres (AC4). Complexity: O(V). */
    public double totalLengthM() {
        double total = 0;
        for (CablePart part : parts) {
            total += part.lengthM();
        }
        return total;
    }
}
