package com.example.graph.flow;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Result of a maximum flow analysis between two spaces (AC5).
 *
 * @param maxFlow      largest robot flow from the origin to the destination, in robots per minute
 * @param flowPerSpace flow that crosses each space with flow greater than 0, sorted by flow
 *                     (largest first), then by space id (D7); the order is kept
 * @param cutSpaces    spaces of the minimum cut, the bottleneck (D6); empty when there is no path
 */
public record FlowResult(double maxFlow,
                         Map<String, Double> flowPerSpace,
                         List<String> cutSpaces) {

    /**
     * Keeps read-only copies of the collections, so the result cannot be changed from outside.
     * The map is copied to a {@link LinkedHashMap} to keep the order of D7.
     *
     * @throws IllegalArgumentException if the flow is negative or a collection is null
     */
    public FlowResult {
        if (maxFlow < 0) {
            throw new IllegalArgumentException("Maximum flow cannot be negative.");
        }
        if (flowPerSpace == null || cutSpaces == null) {
            throw new IllegalArgumentException("Flow per space and cut spaces cannot be null.");
        }
        flowPerSpace = Collections.unmodifiableMap(new LinkedHashMap<>(flowPerSpace));
        cutSpaces = List.copyOf(cutSpaces);
    }
}