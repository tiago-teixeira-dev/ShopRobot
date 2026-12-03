package com.example.graph;

import com.example.graph.map.MapGraph;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The connected parts of a graph and the two methods of {@code MapGraph} that the lessons left out. */
@Disabled("USEI11 #357: the connected parts are not found yet")
class ConnectedComponentsTest {

    private static Graph<String, Integer> graphWithThreeParts() {
        Graph<String, Integer> g = new MapGraph<>(false);
        g.addEdge("A", "B", 1);
        g.addEdge("B", "C", 1);
        g.addEdge("D", "E", 1);
        g.addVertex("F");
        return g;
    }

    private static Set<Set<String>> asSets(List<List<String>> parts) {
        Set<Set<String>> sets = new HashSet<>();
        for (List<String> part : parts) {
            sets.add(new HashSet<>(part));
        }
        return sets;
    }

    @Test
    void givenGraphWithParts_whenConnectedComponents_thenEachPartIsListed() {
        List<List<String>> parts = Algorithms.connectedComponents(graphWithThreeParts());

        assertEquals(3, parts.size());
        assertEquals(Set.of(Set.of("A", "B", "C"), Set.of("D", "E"), Set.of("F")), asSets(parts));
    }

    @Test
    void givenEmptyGraph_whenConnectedComponents_thenNone() {
        assertTrue(Algorithms.connectedComponents(new MapGraph<String, Integer>(false)).isEmpty());
    }

    @Test
    void givenConnectedGraph_whenConnectedComponents_thenOnePartWithEveryVertex() {
        Graph<String, Integer> g = graphWithThreeParts();
        g.addEdge("C", "D", 1);
        g.addEdge("E", "F", 1);

        List<List<String>> parts = Algorithms.connectedComponents(g);

        assertEquals(1, parts.size());
        assertEquals(6, parts.get(0).size());
    }

    @Test
    void givenLongPath_whenConnectedComponents_thenNoStackOverflow() {
        Graph<Integer, Integer> g = new MapGraph<>(false);
        for (int i = 0; i < 50_000; i++) {
            g.addEdge(i, i + 1, 1);
        }

        List<List<Integer>> parts = Algorithms.connectedComponents(g);

        assertEquals(1, parts.size());
        assertEquals(50_001, parts.get(0).size());
    }

    @Test
    void givenUndirectedGraph_whenAdjVertices_thenNeighboursOfTheVertex() {
        Graph<String, Integer> g = graphWithThreeParts();

        assertEquals(Set.of("A", "C"), Set.copyOf(g.adjVertices("B")));
        assertTrue(g.adjVertices("F").isEmpty());
        assertNull(g.adjVertices("Z"), "unknown vertex");
    }

    @Test
    void givenUndirectedGraph_whenIncomingEdges_thenOneEdgeFromEachNeighbour() {
        Graph<String, Integer> g = graphWithThreeParts();

        Set<String> origins = new HashSet<>();
        for (Edge<String, Integer> e : g.incomingEdges("B")) {
            assertEquals("B", e.getVDest());
            origins.add(e.getVOrig());
        }
        assertEquals(Set.of("A", "C"), origins);
        assertNull(g.incomingEdges("Z"));
    }

    @Test
    void givenDirectedGraph_whenIncomingEdges_thenOnlyTheEdgesThatPointToTheVertex() {
        Graph<String, Integer> g = new MapGraph<>(true);
        g.addEdge("A", "B", 1);
        g.addEdge("C", "B", 1);
        g.addEdge("B", "D", 1);

        assertEquals(2, g.incomingEdges("B").size());
        assertEquals(1, g.incomingEdges("D").size());
        assertTrue(g.incomingEdges("A").isEmpty());
    }

    @Test
    void givenUndirectedGraph_whenEdgesAreCounted_thenEachSegmentCountsTwice() {
        Graph<String, Integer> g = graphWithThreeParts();

        assertEquals(3, g.numEdges() / 2, "three segments");
        assertEquals(6, g.numEdges(), "the lesson graph stores one edge in each direction");
    }

    @Test
    void givenRemovedVertex_whenIncomingEdgesUsedByTheLessons_thenTheEdgesGoWithIt() {
        Graph<String, Integer> g = graphWithThreeParts();

        assertTrue(g.removeVertex("B"));

        assertEquals(1, g.numEdges() / 2, "only D-E is left");
        assertNull(g.edge("A", "B"));
        assertTrue(g.adjVertices("A").isEmpty());
    }
}
