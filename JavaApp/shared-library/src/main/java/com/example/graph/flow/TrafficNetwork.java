package com.example.graph.flow;

import com.example.graph.Graph;
import com.example.graph.map.MapGraph;
import com.example.navigation.NavSpace;
import com.example.navigation.NavigationGraph;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * The traffic network of the mall (AC1, AC2): a directed graph of the ESINF lesson classes where
 * every space is split into two nodes (D1) and every link between two spaces becomes two arcs (D2).
 *
 * <ul>
 *   <li>Space {@code v} with capacity {@code c}: arc {@code v.in -> v.out} with weight {@code c}.</li>
 *   <li>Link {@code u - v}: arcs {@code u.out -> v.in} and {@code v.out -> u.in}, both with weight
 *       {@link #INFINITE} (A1).</li>
 * </ul>
 *
 * <p>The weight of an arc is its capacity and is never changed; the flow is kept apart by
 * {@link MaxFlow} (D5), so the same network can be used for several analyses.</p>
 *
 * <p>Complexity of building it: O(n + m) time and space, for n spaces and m links.</p>
 */
public final class TrafficNetwork {

    /**
     * Capacity of the arcs of a link: a link does not limit the flow (A1).
     */
    public static final double INFINITE = Double.POSITIVE_INFINITY;

    private final MapGraph<FlowNode, Double> graph;
    private final Map<String, Double> capacities;
    private final int numLinks;

    private TrafficNetwork(MapGraph<FlowNode, Double> graph, Map<String, Double> capacities, int numLinks) {
        this.graph = graph;
        this.capacities = capacities;
        this.numLinks = numLinks;
    }

    /**
     * Builds the network from the graph of USEI11 (AC1): its spaces with their
     * {@code capacityRobotsPerMin}, and the links given by {@link NavigationGraph#linkedSpaces(String)}.
     *
     * @param navigationGraph graph of the spaces (USEI11)
     * @return the split network
     * @throws IllegalArgumentException if the graph is null
     */
    public static TrafficNetwork of(NavigationGraph navigationGraph) {
        if (navigationGraph == null) {
            throw new IllegalArgumentException("Load the spaces first.");      // D10
        }
        Map<String, Double> capacities = new LinkedHashMap<>();
        Map<String, Set<String>> links = new LinkedHashMap<>();
        for (NavSpace space : navigationGraph.spaces()) {
            capacities.put(space.id(), (double) space.capacityRobotsPerMin());
        }
        for (String spaceId : capacities.keySet()) {
            links.put(spaceId, navigationGraph.linkedSpaces(spaceId));
        }
        return of(capacities, links);
    }

    /**
     * Builds the network from the capacity of each space and the links between them (AC1, AC2).
     * A link may be given in one direction only; it is always used in both (AC2).
     * A link from a space to itself is ignored.
     *
     * @param capacities capacity of each space in robots per minute (non-negative, A2)
     * @param links      for each space, the spaces linked to it
     * @return the split network
     * @throws IllegalArgumentException if a map is null, a capacity is null or negative,
     *                                  or a link names a space without capacity
     */
    public static TrafficNetwork of(Map<String, Double> capacities, Map<String, Set<String>> links) {
        if (capacities == null || links == null) {
            throw new IllegalArgumentException("The capacities and the links cannot be null.");
        }
        MapGraph<FlowNode, Double> graph = new MapGraph<>(true);
        Map<String, Double> copy = new LinkedHashMap<>();

        // D1: every space v becomes v.in -> v.out with its capacity
        for (Map.Entry<String, Double> entry : capacities.entrySet()) {
            String spaceId = entry.getKey();
            Double capacity = entry.getValue();
            if (capacity == null || capacity.isNaN() || capacity.isInfinite() || capacity < 0) {
                throw new IllegalArgumentException("Invalid capacity of space " + spaceId + ": " + capacity);
            }
            graph.addEdge(FlowNode.in(spaceId), FlowNode.out(spaceId), capacity);
            copy.put(spaceId, capacity);
        }

        // D2: every link u - v becomes u.out -> v.in and v.out -> u.in, both infinite (A1)
        int numLinks = 0;
        for (Map.Entry<String, Set<String>> entry : links.entrySet()) {
            String u = entry.getKey();
            Set<String> linked = entry.getValue();
            if (!copy.containsKey(u)) {
                throw new IllegalArgumentException("Link from a space without capacity: " + u);
            }
            if (linked == null) {
                continue;
            }
            for (String v : linked) {
                if (!copy.containsKey(v)) {
                    throw new IllegalArgumentException("Link to a space without capacity: " + v);
                }
                if (u.equals(v)) {
                    continue;                                                   // a link to itself is ignored
                }
                // addEdge returns false if the arc exists: the link was already added from the other side
                if (graph.addEdge(FlowNode.out(u), FlowNode.in(v), INFINITE)) {
                    graph.addEdge(FlowNode.out(v), FlowNode.in(u), INFINITE);
                    numLinks++;
                }
            }
        }
        return new TrafficNetwork(graph, Collections.unmodifiableMap(copy), numLinks);
    }

    /**
     * The split directed graph: vertices are {@link FlowNode}s, the weight of an arc is its capacity.
     *
     * @return the graph (do not change it)
     */
    public Graph<FlowNode, Double> graph() {
        return graph;
    }

    /**
     * Whether the network has a space.
     *
     * @param spaceId id of the space
     * @return true if the space is in the network
     */
    public boolean hasSpace(String spaceId) {
        return spaceId != null && capacities.containsKey(spaceId);
    }

    /**
     * Capacity of a space.
     *
     * @param spaceId id of the space
     * @return its capacity in robots per minute
     * @throws IllegalArgumentException if the space is not in the network
     */
    public double capacity(String spaceId) {
        if (!hasSpace(spaceId)) {
            throw new IllegalArgumentException("Unknown space: " + spaceId);
        }
        return capacities.get(spaceId);
    }

    /**
     * The ids of the spaces of the network.
     *
     * @return read-only set of space ids
     */
    public Set<String> spaces() {
        return capacities.keySet();
    }

    /**
     * Number of spaces (n), for TC-01 and the empirical study.
     *
     * @return number of spaces
     */
    public int numSpaces() {
        return capacities.size();
    }

    /**
     * Number of links between different spaces (m), each counted once.
     *
     * @return number of links
     */
    public int numLinks() {
        return numLinks;
    }
}