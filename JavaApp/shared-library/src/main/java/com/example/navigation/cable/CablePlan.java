package com.example.navigation.cable;

import com.example.navigation.NavEdge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cable plan of USEI14: a minimum spanning forest of the navigation graph, one tree per connected part.
 *
 * <p>Only the parts are stored; the number of parts, the chosen segments and the total length are worked out
 * from them, so they can never disagree with each other.</p>
 *
 * @param parts the connected parts, numbered like USEI11: most vertices first, then most connections,
 *              then the smallest vertex id
 */
public record CablePlan(List<CablePart> parts) {

    public CablePlan {
        parts = List.copyOf(parts);
    }

    /** Number of connected parts of the graph (AC3). */
    public int numberOfParts() {
        return parts.size();
    }

    /** Every chosen segment, part after part (AC4). */
    public List<NavEdge> segments() {
        List<NavEdge> all = new ArrayList<>();
        for (CablePart part : parts) {
            all.addAll(part.segments());
        }
        return Collections.unmodifiableList(all);
    }

    /** Total length of cable, in metres (AC4). */
    public double totalLengthM() {
        double total = 0;
        for (CablePart part : parts) {
            total += part.lengthM();
        }
        return total;
    }
}
