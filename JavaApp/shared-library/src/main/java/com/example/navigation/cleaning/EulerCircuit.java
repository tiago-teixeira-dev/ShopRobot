package com.example.navigation.cleaning;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Closed tour that uses every edge use exactly once (USEI16, D6): Hierholzer's algorithm, iterative.
 */
public final class EulerCircuit {

    private EulerCircuit() {
    }

    /** One entry of the stack: the vertex reached and the index of the use walked to reach it (-1 for the start). */
    private record Visit(int vertex, int useIndex) {
    }

    /**
     * Returns the steps of a closed tour that starts and ends at the start vertex and uses each edge use once;
     * refuses uses with an odd vertex or a start vertex outside them. Complexity: O(E).
     */
    public static List<RouteStep> from(List<EdgeUse> uses, int startVertexId) {
        if (uses.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Integer, List<Integer>> usesAt = usesByVertex(uses);
        if (!usesAt.containsKey(startVertexId)) {
            throw new IllegalArgumentException("vertex " + startVertexId + " has no segments");
        }
        boolean[] walked = new boolean[uses.size()];
        Map<Integer, Integer> nextUse = new HashMap<>();
        Deque<Visit> stack = new ArrayDeque<>();
        List<Visit> circuit = new ArrayList<>();
        stack.push(new Visit(startVertexId, -1));
        while (!stack.isEmpty()) {
            Visit top = stack.peek();
            List<Integer> here = usesAt.get(top.vertex());
            int i = nextUse.getOrDefault(top.vertex(), 0);
            while (i < here.size() && walked[here.get(i)]) {
                i++;
            }
            nextUse.put(top.vertex(), i);
            if (i < here.size()) {
                // Walk an unused segment and go on from its other end.
                int use = here.get(i);
                walked[use] = true;
                stack.push(new Visit(otherEnd(uses.get(use), top.vertex()), use));
            } else {
                // Stuck: this visit is final; the sub-tours are spliced in when the stack unwinds.
                stack.pop();
                if (top.useIndex() >= 0) {
                    circuit.add(top);
                }
            }
        }
        if (circuit.size() != uses.size()) {
            throw new IllegalArgumentException("the segments are not connected");
        }
        Collections.reverse(circuit);
        return toSteps(uses, circuit, startVertexId);
    }

    /** Returns the indexes of the uses at each vertex; refuses an odd vertex. Complexity: O(E). */
    private static Map<Integer, List<Integer>> usesByVertex(List<EdgeUse> uses) {
        Map<Integer, List<Integer>> usesAt = new HashMap<>();
        for (int i = 0; i < uses.size(); i++) {
            usesAt.computeIfAbsent(uses.get(i).edge().vertexA(), k -> new ArrayList<>()).add(i);
            usesAt.computeIfAbsent(uses.get(i).edge().vertexB(), k -> new ArrayList<>()).add(i);
        }
        for (Map.Entry<Integer, List<Integer>> entry : usesAt.entrySet()) {
            if (entry.getValue().size() % 2 == 1) {
                throw new IllegalArgumentException("vertex " + entry.getKey() + " is odd");
            }
        }
        return usesAt;
    }

    /** Returns the vertex at the other end of the use. Complexity: O(1). */
    private static int otherEnd(EdgeUse use, int vertex) {
        return use.edge().vertexA() == vertex ? use.edge().vertexB() : use.edge().vertexA();
    }

    /** Turns the visits in order into steps from the start vertex. Complexity: O(E). */
    private static List<RouteStep> toSteps(List<EdgeUse> uses, List<Visit> circuit, int startVertexId) {
        List<RouteStep> steps = new ArrayList<>();
        int from = startVertexId;
        for (Visit visit : circuit) {
            EdgeUse use = uses.get(visit.useIndex());
            steps.add(new RouteStep(from, visit.vertex(), use.edge(), use.repeated()));
            from = visit.vertex();
        }
        return steps;
    }
}
