package com.example.graph.flow;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.navigation.NavigationGraph;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests of {@link TrafficNetwork} (AC1, AC2, D1, D2).
 *
 * <p>Example of the readme (capacities in robots per minute):</p>
 * <pre>
 * A(10) — B(4) — D(10)
 * A(10) — C(3) — D(10)
 * B — C
 * </pre>
 */
class TrafficNetworkTest {

    /** Capacities of the readme example. */
    private static Map<String, Double> capacities() {
        Map<String, Double> capacities = new LinkedHashMap<>();
        capacities.put("A", 10.0);
        capacities.put("B", 4.0);
        capacities.put("C", 3.0);
        capacities.put("D", 10.0);
        return capacities;
    }

    /** Links of the readme example, each given in one direction only (AC2: both are used). */
    private static Map<String, Set<String>> links() {
        Map<String, Set<String>> links = new HashMap<>();
        links.put("A", Set.of("B", "C"));
        links.put("B", Set.of("C", "D"));
        links.put("C", Set.of("D"));
        return links;
    }

    private static TrafficNetwork example() {
        return TrafficNetwork.of(capacities(), links());
    }

    private static double weight(Graph<FlowNode, Double> graph, FlowNode from, FlowNode to) {
        Edge<FlowNode, Double> edge = graph.edge(from, to);
        assertNotNull(edge, "Missing arc " + from + " -> " + to);
        return edge.getWeight();
    }

    // ---------------------------------------------------------------- AC1, D1

    @Test
    void AC1_eachSpaceIsSplitWithItsCapacity() {
        Graph<FlowNode, Double> graph = example().graph();

        assertEquals(10.0, weight(graph, FlowNode.in("A"), FlowNode.out("A")));
        assertEquals(4.0, weight(graph, FlowNode.in("B"), FlowNode.out("B")));
        assertEquals(3.0, weight(graph, FlowNode.in("C"), FlowNode.out("C")));
        assertEquals(10.0, weight(graph, FlowNode.in("D"), FlowNode.out("D")));
    }

    @Test
    void AC1_graphIsDirectedWithTwoNodesPerSpace() {
        Graph<FlowNode, Double> graph = example().graph();

        assertTrue(graph.isDirected());
        assertEquals(8, graph.vertices().size());
    }

    @Test
    void AC1_noArcFromOutBackToInOfTheSameSpace() {
        Graph<FlowNode, Double> graph = example().graph();

        assertNull(graph.edge(FlowNode.out("A"), FlowNode.in("A")));
    }

    @Test
    void AC1_countsSpacesAndLinks() {
        TrafficNetwork network = example();

        assertEquals(4, network.numSpaces());
        assertEquals(5, network.numLinks());
        assertEquals(Set.of("A", "B", "C", "D"), network.spaces());
    }

    @Test
    void AC1_capacityAndHasSpace() {
        TrafficNetwork network = example();

        assertEquals(4.0, network.capacity("B"));
        assertTrue(network.hasSpace("C"));
        assertFalse(network.hasSpace("Z"));
        assertFalse(network.hasSpace(null));
    }

    @Test
    void capacityOfUnknownSpaceIsRefused() {
        TrafficNetwork network = example();

        assertThrows(IllegalArgumentException.class, () -> network.capacity("Z"));
    }

    @Test
    void zeroCapacityIsAccepted() {
        Map<String, Double> capacities = capacities();
        capacities.put("B", 0.0);

        TrafficNetwork network = TrafficNetwork.of(capacities, links());

        assertEquals(0.0, weight(network.graph(), FlowNode.in("B"), FlowNode.out("B")));
    }

    // ---------------------------------------------------------------- AC2, D2

    @Test
    void AC2_eachLinkIsTwoInfiniteArcs() {
        Graph<FlowNode, Double> graph = example().graph();

        assertEquals(TrafficNetwork.INFINITE, weight(graph, FlowNode.out("A"), FlowNode.in("B")));
        assertEquals(TrafficNetwork.INFINITE, weight(graph, FlowNode.out("B"), FlowNode.in("A")));
        assertEquals(TrafficNetwork.INFINITE, weight(graph, FlowNode.out("B"), FlowNode.in("C")));
        assertEquals(TrafficNetwork.INFINITE, weight(graph, FlowNode.out("C"), FlowNode.in("B")));
    }

    @Test
    void AC2_totalArcsAreOnePerSpaceAndTwoPerLink() {
        Graph<FlowNode, Double> graph = example().graph();

        assertEquals(4 + 2 * 5, graph.edges().size());
    }

    @Test
    void AC2_linkGivenInBothDirectionsIsCountedOnce() {
        Map<String, Set<String>> links = new HashMap<>();
        links.put("A", Set.of("B"));
        links.put("B", Set.of("A"));

        TrafficNetwork network = TrafficNetwork.of(capacities(), links);

        assertEquals(1, network.numLinks());
        assertEquals(4 + 2, network.graph().edges().size());
    }

    @Test
    void linkToItselfIsIgnored() {
        Map<String, Set<String>> links = new HashMap<>();
        links.put("A", Set.of("A", "B"));

        TrafficNetwork network = TrafficNetwork.of(capacities(), links);

        assertEquals(1, network.numLinks());
        assertNull(network.graph().edge(FlowNode.out("A"), FlowNode.in("A")));
    }

    @Test
    void spaceWithoutLinksIsStillInTheNetwork() {
        TrafficNetwork network = TrafficNetwork.of(capacities(), new HashMap<>());

        assertEquals(4, network.numSpaces());
        assertEquals(0, network.numLinks());
        assertEquals(10.0, weight(network.graph(), FlowNode.in("A"), FlowNode.out("A")));
    }

    // ---------------------------------------------------------------- invalid input

    @Test
    void negativeCapacityIsRefused() {
        Map<String, Double> capacities = capacities();
        capacities.put("B", -1.0);

        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(capacities, links()));
    }

    @Test
    void nullCapacityIsRefused() {
        Map<String, Double> capacities = capacities();
        capacities.put("B", null);

        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(capacities, links()));
    }

    @Test
    void infiniteOrNaNCapacityIsRefused() {
        Map<String, Double> infinite = capacities();
        infinite.put("B", Double.POSITIVE_INFINITY);
        Map<String, Double> nan = capacities();
        nan.put("B", Double.NaN);

        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(infinite, links()));
        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(nan, links()));
    }

    @Test
    void linkToUnknownSpaceIsRefused() {
        Map<String, Set<String>> links = new HashMap<>();
        links.put("A", Set.of("Z"));

        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(capacities(), links));
    }

    @Test
    void nullMapsAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(null, links()));
        assertThrows(IllegalArgumentException.class, () -> TrafficNetwork.of(capacities(), null));
    }

    @Test
    void nullNavigationGraphIsRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> TrafficNetwork.of((NavigationGraph) null));

        assertEquals("Load the spaces first.", e.getMessage());
    }
}