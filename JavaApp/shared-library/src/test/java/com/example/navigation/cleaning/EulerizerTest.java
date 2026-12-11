package com.example.navigation.cleaning;

import com.example.navigation.NavEdge;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.example.navigation.cleaning.MeshFixture.edge;
import static com.example.navigation.cleaning.MeshFixture.map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Disabled("USEI16: enabled with #398")
class EulerizerTest {

    /** Number of uses of each vertex: its degree after the Eulerization. */
    private static Map<Integer, Integer> degrees(List<EdgeUse> uses) {
        Map<Integer, Integer> degree = new HashMap<>();
        for (EdgeUse use : uses) {
            degree.merge(use.edge().vertexA(), 1, Integer::sum);
            degree.merge(use.edge().vertexB(), 1, Integer::sum);
        }
        return degree;
    }

    /** Edge ids of the repeated uses, in increasing order. */
    private static List<Integer> repeatedIds(List<EdgeUse> uses) {
        return uses.stream().filter(EdgeUse::repeated).map(u -> u.edge().edgeId()).sorted().toList();
    }

    /** D5: an Eulerian map gets no copies. */
    @Test
    void alreadyEulerianAddsNothing() {
        List<EdgeUse> uses = Eulerizer.eulerize(SpaceMesh.of(map(MeshFixture.square())));

        assertEquals(4, uses.size());
        assertTrue(repeatedIds(uses).isEmpty());
    }

    /** D5: the two odd ends of a path get the whole path repeated. */
    @Test
    void pathOfTwoSegmentsRepeatsBoth() {
        List<EdgeUse> uses = Eulerizer.eulerize(SpaceMesh.of(map(MeshFixture.path())));

        assertEquals(4, uses.size());
        assertEquals(List.of(1, 2), repeatedIds(uses));
    }

    /** D5: one segment alone is walked there and back. */
    @Test
    void singleSegmentIsRepeated() {
        List<EdgeUse> uses = Eulerizer.eulerize(SpaceMesh.of(map(edge(7, 1, 2, 2))));

        assertEquals(2, uses.size());
        assertEquals(List.of(7), repeatedIds(uses));
    }

    /** D5: the closest odd vertices are paired first (square with two tails: A-E and C-F are repeated). */
    @Test
    void pairsTheClosestOddVertices() {
        NavEdge[] square = MeshFixture.square();
        List<EdgeUse> uses = Eulerizer.eulerize(SpaceMesh.of(map(square[0], square[1], square[2], square[3],
                edge(5, 1, 5, 1), edge(6, 3, 6, 1))));

        assertEquals(List.of(5, 6), repeatedIds(uses));
    }

    /** D5: after the Eulerization every vertex has an even number of uses. */
    @Test
    void afterEulerizationEveryVertexIsEven() {
        NavEdge[] square = MeshFixture.square();
        List<EdgeUse> uses = Eulerizer.eulerize(SpaceMesh.of(map(square[0], square[1], square[2], square[3],
                edge(5, 1, 5, 1), edge(6, 3, 6, 1), edge(7, 6, 7, 4))));

        for (int degree : degrees(uses).values()) {
            assertEquals(0, degree % 2);
        }
    }

    /** A4: a map in separate pieces cannot be made Eulerian inside the space. */
    @Test
    void separatePiecesAreRefused() {
        SpaceMesh mesh = SpaceMesh.of(map(edge(1, 1, 2, 1), edge(2, 3, 4, 1)));

        assertThrows(IllegalArgumentException.class, () -> Eulerizer.eulerize(mesh));
    }
}
