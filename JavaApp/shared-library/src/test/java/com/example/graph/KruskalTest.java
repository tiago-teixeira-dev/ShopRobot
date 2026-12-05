package com.example.graph;

import com.example.graph.map.MapGraph;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** USEI14 (#382): Kruskal's algorithm in the algorithms of the lessons, on a generic graph. */
class KruskalTest {

    /** Builds an undirected graph with three parts: A-B-C-D (with cycles), E-F and G alone. Complexity: O(1). */
    private static Graph<String, Integer> graphWithThreeParts() {
        Graph<String, Integer> g = new MapGraph<>(false);
        g.addEdge("A", "C", 1);
        g.addEdge("B", "C", 2);
        g.addEdge("A", "B", 4);
        g.addEdge("B", "D", 5);
        g.addEdge("C", "D", 8);
        g.addEdge("E", "F", 3);
        g.addVertex("G");
        return g;
    }

    /** Sums the weights of an undirected graph, each edge once. Complexity: O(E). */
    private static int totalWeight(Graph<String, Integer> g) {
        int total = 0;
        for (Edge<String, Integer> edge : g.edges()) {
            total += edge.getWeight();
        }
        return total / 2;
    }

    /** Returns the parts of a graph as sets of vertices, so the order does not matter. Complexity: O(V + E). */
    private static Set<Set<String>> partsOf(Graph<String, Integer> g) {
        Set<Set<String>> sets = new HashSet<>();
        for (List<String> part : Algorithms.connectedComponents(g)) {
            sets.add(new HashSet<>(part));
        }
        return sets;
    }

    @Test
    @DisplayName("Given a graph with three parts, when Kruskal, then the forest has the shortest edges with no cycle")
    void givenGraphWithThreeParts_whenKruskal_thenMinimumSpanningForest() {
        Graph<String, Integer> forest = Algorithms.kruskal(graphWithThreeParts(), Comparator.naturalOrder());

        assertEquals(7, forest.numVertices());
        assertEquals(2 * (7 - 3), forest.numEdges(), "V - parts edges, each kept in both directions");
        assertEquals(1 + 2 + 3 + 5, totalWeight(forest));
        assertNotNull(forest.edge("A", "C"));
        assertNotNull(forest.edge("B", "C"));
        assertNotNull(forest.edge("B", "D"));
        assertNotNull(forest.edge("E", "F"));
        assertNull(forest.edge("A", "B"), "A and B were already joined through C");
        assertNull(forest.edge("C", "D"), "C and D were already joined through B");
    }

    @Test
    @DisplayName("Given a graph with three parts, when Kruskal, then the forest has the same parts")
    void givenGraphWithThreeParts_whenKruskal_thenSameParts() {
        Graph<String, Integer> g = graphWithThreeParts();

        Graph<String, Integer> forest = Algorithms.kruskal(g, Comparator.naturalOrder());

        assertEquals(partsOf(g), partsOf(forest));
    }

    @Test
    @DisplayName("Given a directed graph, when Kruskal, then refused")
    void givenDirectedGraph_whenKruskal_thenRefused() {
        Graph<String, Integer> g = new MapGraph<>(true);
        g.addEdge("A", "B", 1);

        assertThrows(IllegalArgumentException.class, () -> Algorithms.kruskal(g, Comparator.naturalOrder()));
    }

    @Test
    @DisplayName("Given a graph, when Kruskal, then the graph is not changed")
    void givenGraph_whenKruskal_thenGraphIsNotChanged() {
        Graph<String, Integer> g = graphWithThreeParts();
        Graph<String, Integer> before = g.clone();

        Algorithms.kruskal(g, Comparator.naturalOrder());

        assertEquals(before, g);
    }
}
