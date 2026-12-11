package com.example.graph.flow;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests of {@link MaxFlow} (AC2 to AC5, A4, D3, D6, D7, D10).
 *
 * <p>Example of the readme (capacities in robots per minute):</p>
 * <pre>
 * A(10) — B(4) — D(10)
 * A(10) — C(3) — D(10)
 * B — C
 * </pre>
 * <p>From A to D: maximum flow 7 (4 through B, 3 through C); minimum cut {B, C}.</p>
 */
class MaxFlowTest {

    private static final double DELTA = 1e-9;

    // ---------------------------------------------------------------- helpers

    private static Map<String, Double> capacities(Object... idAndCapacity) {
        Map<String, Double> capacities = new LinkedHashMap<>();
        for (int i = 0; i < idAndCapacity.length; i += 2) {
            capacities.put((String) idAndCapacity[i], ((Number) idAndCapacity[i + 1]).doubleValue());
        }
        return capacities;
    }

    /** Links given as pairs "A-B"; each pair is stored in one direction only. */
    private static Map<String, Set<String>> links(String... pairs) {
        Map<String, Set<String>> links = new HashMap<>();
        for (String pair : pairs) {
            String[] ends = pair.split("-");
            links.computeIfAbsent(ends[0], k -> new HashSet<>()).add(ends[1]);
        }
        return links;
    }

    private static TrafficNetwork example() {
        return TrafficNetwork.of(capacities("A", 10, "B", 4, "C", 3, "D", 10),
                links("A-B", "A-C", "B-C", "B-D", "C-D"));
    }

    private static double cutCapacity(TrafficNetwork network, List<String> cut) {
        double sum = 0;
        for (String space : cut) {
            sum += network.capacity(space);
        }
        return sum;
    }

    // ---------------------------------------------------------------- AC3, D10: invalid requests

    @Test
    void AC3_sameOriginAndDestinationIsRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> MaxFlow.compute(example(), "A", "A"));

        assertEquals("Origin and destination must be different.", e.getMessage());
    }

    @Test
    void unknownSpaceIsRefused() {
        IllegalArgumentException origin = assertThrows(IllegalArgumentException.class,
                () -> MaxFlow.compute(example(), "Z", "D"));
        IllegalArgumentException destination = assertThrows(IllegalArgumentException.class,
                () -> MaxFlow.compute(example(), "A", "Z"));

        assertEquals("Unknown space: Z.", origin.getMessage());
        assertEquals("Unknown space: Z.", destination.getMessage());
    }

    @Test
    void nullSpaceIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> MaxFlow.compute(example(), null, "D"));
        assertThrows(IllegalArgumentException.class, () -> MaxFlow.compute(example(), "A", null));
    }

    @Test
    void nullNetworkIsRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> MaxFlow.compute(null, "A", "D"));

        assertEquals("Load the spaces first.", e.getMessage());
    }

    // ---------------------------------------------------------------- AC4: maximum flow

    @Test
    void AC4_readmeExampleGivesSeven() {
        FlowResult result = MaxFlow.compute(example(), "A", "D");

        assertEquals(7.0, result.maxFlow(), DELTA);
    }

    @Test
    void AC4_parallelPathsAreAdded() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 10, "B", 4, "C", 3, "D", 10),
                links("A-B", "B-D", "A-C", "C-D"));

        assertEquals(7.0, MaxFlow.compute(network, "A", "D").maxFlow(), DELTA);
    }

    @Test
    void AC4_originCapacityLimits() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 2, "B", 4, "C", 3, "D", 10),
                links("A-B", "A-C", "B-C", "B-D", "C-D"));

        FlowResult result = MaxFlow.compute(network, "A", "D");

        assertEquals(2.0, result.maxFlow(), DELTA);
        assertEquals(List.of("A"), result.cutSpaces());
    }

    @Test
    void AC4_destinationCapacityLimits() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 10, "B", 4, "C", 3, "D", 5),
                links("A-B", "A-C", "B-C", "B-D", "C-D"));

        FlowResult result = MaxFlow.compute(network, "A", "D");

        assertEquals(5.0, result.maxFlow(), DELTA);
        assertEquals(List.of("D"), result.cutSpaces());
    }

    @Test
    void AC4_directLinkGivesTheSmallerCapacity() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 5, "D", 3), links("A-D"));

        FlowResult result = MaxFlow.compute(network, "A", "D");

        assertEquals(3.0, result.maxFlow(), DELTA);
        assertEquals(List.of("D"), result.cutSpaces());
    }

    @Test
    void zeroCapacitySpaceBlocksItsPaths() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 10, "B", 0, "C", 3, "D", 10),
                links("A-B", "A-C", "B-C", "B-D", "C-D"));

        FlowResult result = MaxFlow.compute(network, "A", "D");

        assertEquals(3.0, result.maxFlow(), DELTA);
        assertFalse(result.flowPerSpace().containsKey("B"));
    }

    @Test
    void decimalCapacities() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 10, "B", 2.5, "C", 1.25, "D", 10),
                links("A-B", "A-C", "B-C", "B-D", "C-D"));

        assertEquals(3.75, MaxFlow.compute(network, "A", "D").maxFlow(), DELTA);
    }

    // ---------------------------------------------------------------- AC2: both directions

    @Test
    void AC2_flowUsesBothDirections() {
        // links stored as A-B, B-D, ...: the flow from D to A uses them backwards
        FlowResult result = MaxFlow.compute(example(), "D", "A");

        assertEquals(7.0, result.maxFlow(), DELTA);
    }

    // ---------------------------------------------------------------- A4: no path

    @Test
    void noPathGivesZero() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 10, "B", 4, "C", 3, "D", 10, "E", 5),
                links("A-B", "A-C", "B-C", "B-D", "C-D"));

        FlowResult result = MaxFlow.compute(network, "A", "E");

        assertEquals(0.0, result.maxFlow(), DELTA);
        assertTrue(result.cutSpaces().isEmpty());
        assertTrue(result.flowPerSpace().isEmpty());
    }

    @Test
    void zeroCapacityOriginGivesZeroAndNoCut() {
        TrafficNetwork network = TrafficNetwork.of(capacities("A", 0, "D", 10), links("A-D"));

        FlowResult result = MaxFlow.compute(network, "A", "D");

        assertEquals(0.0, result.maxFlow(), DELTA);
        assertTrue(result.cutSpaces().isEmpty());      // A4 kept: no flow, no cut space
    }

    // ---------------------------------------------------------------- AC5, D6, D7: result

    @Test
    void AC5_cutIsTheSaturatedSpaces() {
        FlowResult result = MaxFlow.compute(example(), "A", "D");

        assertEquals(List.of("B", "C"), result.cutSpaces());
    }

    @Test
    void AC5_flowPerSpace() {
        FlowResult result = MaxFlow.compute(example(), "A", "D");

        Map<String, Double> flow = result.flowPerSpace();
        assertEquals(4, flow.size());
        assertEquals(7.0, flow.get("A"), DELTA);
        assertEquals(4.0, flow.get("B"), DELTA);
        assertEquals(3.0, flow.get("C"), DELTA);
        assertEquals(7.0, flow.get("D"), DELTA);
    }

    @Test
    void D7_flowPerSpaceIsSortedByFlowThenById() {
        FlowResult result = MaxFlow.compute(example(), "A", "D");

        assertEquals(List.of("A", "D", "B", "C"), new ArrayList<>(result.flowPerSpace().keySet()));
    }

    @Test
    void cutCapacityEqualsMaxFlow() {
        //        P1(5) — Q1(4)
        // S(100) P2(6) <        > T(100)
        //        P3(7) — Q2(8)
        TrafficNetwork network = TrafficNetwork.of(
                capacities("S", 100, "P1", 5, "P2", 6, "P3", 7, "Q1", 4, "Q2", 8, "T", 100),
                links("S-P1", "S-P2", "S-P3", "P1-Q1", "P2-Q1", "P2-Q2", "P3-Q2", "Q1-T", "Q2-T"));

        FlowResult result = MaxFlow.compute(network, "S", "T");

        assertEquals(12.0, result.maxFlow(), DELTA);
        assertEquals(result.maxFlow(), cutCapacity(network, result.cutSpaces()), DELTA);
        assertEquals(List.of("Q1", "Q2"), result.cutSpaces());
    }

    @Test
    void cutCapacityEqualsMaxFlowInTheReadmeExample() {
        TrafficNetwork network = example();
        FlowResult result = MaxFlow.compute(network, "A", "D");

        assertEquals(result.maxFlow(), cutCapacity(network, result.cutSpaces()), DELTA);
    }

    // ---------------------------------------------------------------- D5: network is not changed

    @Test
    void D5_sameNetworkCanBeUsedTwice() {
        TrafficNetwork network = example();

        FlowResult first = MaxFlow.compute(network, "A", "D");
        FlowResult second = MaxFlow.compute(network, "A", "D");

        assertEquals(first, second);
        assertEquals(4.0, network.capacity("B"));
    }
}