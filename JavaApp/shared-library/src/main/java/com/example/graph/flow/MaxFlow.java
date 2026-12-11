package com.example.graph.flow;

import com.example.graph.Edge;
import com.example.graph.Graph;

import java.util.*;

/**
 * Maximum robot flow between two spaces and its minimum cut (AC4, AC5), with Edmonds–Karp (D4):
 * Ford–Fulkerson where every augmenting path is found with a BFS on the residual network.
 *
 * <p>The network is never changed: the flow of each arc is kept in a {@code Map<Edge, Double>} (D5).
 * The key is the {@link Edge} of the ESINF lessons, whose {@code equals} and {@code hashCode} use only
 * the two vertices, not the weight.</p>
 *
 * <ul>
 *   <li>Residual of an arc {@code u -> v}: {@code capacity - flow}.</li>
 *   <li>Residual of its reverse {@code v -> u}: {@code flow} (flow that can be sent back).</li>
 * </ul>
 *
 * <p>The split network never has two opposite arcs between the same two nodes, so a step
 * {@code u -> v} of a path is a forward arc if {@code graph.edge(u, v)} exists, and the reverse of
 * {@code graph.edge(v, u)} otherwise.</p>
 *
 * <p>Complexity: O(V · E²) time, O(V + E) space, with V = 2n and E = n + 2m.</p>
 */
public final class MaxFlow {

    /**
     * Tolerance for comparing doubles (D8): a residual counts only if it is greater than this.
     */
    static final double EPS = 1e-9;

    private MaxFlow() {
    }

    /**
     * Computes the maximum flow from the origin to the destination, the flow through each space
     * and the spaces of a minimum cut (AC4, AC5).
     *
     * <p>Source = {@code origin.in}, sink = {@code destination.out} (D3), so the capacities of the
     * origin and of the destination also limit the flow.</p>
     *
     * @param network     traffic network
     * @param origin      id of the origin space
     * @param destination id of the destination space
     * @return maximum flow, flow per space (D7) and cut spaces (D6); flow 0 and no cut space if there is no path (A4)
     * @throws IllegalArgumentException (D10) "Load the spaces first." if the network is null;
     *                                  "Origin and destination must be different." if they are the same;
     *                                  "Unknown space: X." if a space is not in the network
     */
    public static FlowResult compute(TrafficNetwork network, String origin, String destination) {
        if (network == null) {
            throw new IllegalArgumentException("Load the spaces first.");
        }
        if (!network.hasSpace(origin)) {
            throw new IllegalArgumentException("Unknown space: " + origin + ".");
        }
        if (!network.hasSpace(destination)) {
            throw new IllegalArgumentException("Unknown space: " + destination + ".");
        }
        if (origin.equals(destination)) {
            throw new IllegalArgumentException("Origin and destination must be different.");
        }

        Graph<FlowNode, Double> graph = network.graph();
        FlowNode source = FlowNode.in(origin);
        FlowNode sink = FlowNode.out(destination);
        Map<Edge<FlowNode, Double>, Double> flow = new HashMap<>();
        Map<FlowNode, List<Edge<FlowNode, Double>>> incoming = incomingArcs(graph);

        // D4: Edmonds–Karp, one shortest augmenting path per BFS
        double maxFlow = 0;
        Map<FlowNode, FlowNode> parent = bfs(graph, incoming, flow, source);
        while (parent.containsKey(sink)) {
            double bottleneck = Double.POSITIVE_INFINITY;
            for (FlowNode v = sink; !v.equals(source); v = parent.get(v)) {
                bottleneck = Math.min(bottleneck, residual(graph, flow, parent.get(v), v));
            }
            for (FlowNode v = sink; !v.equals(source); v = parent.get(v)) {
                FlowNode u = parent.get(v);
                Edge<FlowNode, Double> forward = graph.edge(u, v);
                if (forward != null) {
                    flow.put(forward, flowOf(flow, forward) + bottleneck);
                } else {
                    Edge<FlowNode, Double> back = graph.edge(v, u);
                    flow.put(back, flowOf(flow, back) - bottleneck);
                }
            }
            maxFlow += bottleneck;
            parent = bfs(graph, incoming, flow, source);
        }

        // D6: the last BFS did not reach the sink; its reached nodes are one side of the minimum cut
        Collection<FlowNode> reachable = parent.keySet();
        List<String> cut = new ArrayList<>();
        for (String space : network.spaces()) {
            if (reachable.contains(FlowNode.in(space)) && !reachable.contains(FlowNode.out(space))) {
                cut.add(space);
            }
        }
        if (maxFlow <= EPS) {
            cut.clear();                                                        // A4: no path, no cut space
        }
        Collections.sort(cut);

        // D7: flow of in(v) -> out(v), largest first, then by id
        List<Map.Entry<String, Double>> spaces = new ArrayList<>();
        for (String space : network.spaces()) {
            double value = flowOf(flow, graph.edge(FlowNode.in(space), FlowNode.out(space)));
            if (value > EPS) {
                spaces.add(Map.entry(space, value));
            }
        }
        spaces.sort((a, b) -> {
            int byFlow = Double.compare(b.getValue(), a.getValue());
            return byFlow != 0 ? byFlow : a.getKey().compareTo(b.getKey());
        });
        Map<String, Double> flowPerSpace = new LinkedHashMap<>();
        for (Map.Entry<String, Double> entry : spaces) {
            flowPerSpace.put(entry.getKey(), entry.getValue());
        }

        return new FlowResult(maxFlow, flowPerSpace, cut);
    }

    /**
     * The arcs that enter each node, computed once in O(V + E), so the BFS does not call
     * {@code incomingEdges} (O(V) per call in a directed {@code MapGraph}).
     *
     * @param graph split network
     * @return for each node, the arcs whose destination is that node (empty list if none)
     */
    private static Map<FlowNode, List<Edge<FlowNode, Double>>> incomingArcs(Graph<FlowNode, Double> graph) {
        Map<FlowNode, List<Edge<FlowNode, Double>>> incoming = new HashMap<>();
        for (FlowNode node : graph.vertices()) {
            incoming.put(node, new ArrayList<>());
        }
        for (Edge<FlowNode, Double> e : graph.edges()) {
            incoming.get(e.getVDest()).add(e);
        }
        return incoming;
    }

    /**
     * BFS on the residual network (D4): follows an arc if {@code capacity - flow > EPS}, and the
     * reverse of an arc if {@code flow > EPS}.
     *
     * @param graph    split network
     * @param incoming arcs that enter each node (see {@link #incomingArcs(Graph)})
     * @param flow     current flow of each arc
     * @param source   start node
     * @return the parent of each node reached (the source maps to itself), so the caller can rebuild
     * the path and use {@code keySet()} as the reachable set for the cut (D6)
     */
    private static Map<FlowNode, FlowNode> bfs(Graph<FlowNode, Double> graph,
                                               Map<FlowNode, List<Edge<FlowNode, Double>>> incoming,
                                               Map<Edge<FlowNode, Double>, Double> flow,
                                               FlowNode source) {

        Map<FlowNode, FlowNode> parent = new HashMap<>();
        Queue<FlowNode> queue = new ArrayDeque<>();
        parent.put(source, source);
        queue.add(source);
        while (!queue.isEmpty()) {
            FlowNode u = queue.remove();
            for (Edge<FlowNode, Double> e : graph.outgoingEdges(u)) {              // forward arcs
                FlowNode v = e.getVDest();
                if (!parent.containsKey(v) && e.getWeight() - flowOf(flow, e) > EPS) {
                    parent.put(v, u);
                    queue.add(v);
                }
            }
            for (Edge<FlowNode, Double> e : incoming.get(u)) {                     // reverse arcs
                FlowNode v = e.getVOrig();
                if (!parent.containsKey(v) && flowOf(flow, e) > EPS) {
                    parent.put(v, u);
                    queue.add(v);
                }
            }
        }
        return parent;
    }

    /**
     * Residual capacity of the step {@code u -> v} of a path.
     *
     * @param graph split network
     * @param flow  current flow of each arc
     * @param u     node before the step
     * @param v     node after the step
     * @return {@code capacity - flow} if {@code u -> v} is an arc, otherwise the flow of {@code v -> u}
     */
    private static double residual(Graph<FlowNode, Double> graph,
                                   Map<Edge<FlowNode, Double>, Double> flow,
                                   FlowNode u, FlowNode v) {

        Edge<FlowNode, Double> forward = graph.edge(u, v);
        if (forward != null) {
            return forward.getWeight() - flowOf(flow, forward);
        }
        return flowOf(flow, graph.edge(v, u));
    }

    /**
     * Current flow of an arc.
     *
     * @param flow current flow of each arc
     * @param edge the arc
     * @return its flow, or 0 if it has none yet
     */
    private static double flowOf(Map<Edge<FlowNode, Double>, Double> flow, Edge<FlowNode, Double> edge) {
        return flow.getOrDefault(edge, 0.0);
    }
}