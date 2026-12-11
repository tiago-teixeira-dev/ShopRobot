package com.example.navigation.cleaning;

import com.example.navigation.NavEdge;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.example.navigation.cleaning.MeshFixture.edge;
import static com.example.navigation.cleaning.MeshFixture.uses;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Disabled("USEI16: enabled with #399")
class EulerCircuitTest {

    /** Checks that the steps follow each other and start and end at the start vertex. */
    private static void assertClosedTour(List<RouteStep> steps, int start) {
        assertEquals(start, steps.get(0).fromVertex());
        assertEquals(start, steps.get(steps.size() - 1).toVertex());
        for (int i = 1; i < steps.size(); i++) {
            assertEquals(steps.get(i - 1).toVertex(), steps.get(i).fromVertex());
        }
        for (RouteStep step : steps) {
            NavEdge e = step.edge();
            assertTrue((e.vertexA() == step.fromVertex() && e.vertexB() == step.toVertex())
                    || (e.vertexB() == step.fromVertex() && e.vertexA() == step.toVertex()));
        }
    }

    /** Number of times each edge id is walked. */
    private static Map<Integer, Integer> timesWalked(List<RouteStep> steps) {
        Map<Integer, Integer> times = new HashMap<>();
        for (RouteStep step : steps) {
            times.merge(step.edge().edgeId(), 1, Integer::sum);
        }
        return times;
    }

    /** D6: the square is walked once around, from A back to A. */
    @Test
    void squareIsWalkedOnceAround() {
        List<RouteStep> steps = EulerCircuit.from(uses(MeshFixture.square()), 1);

        assertEquals(4, steps.size());
        assertClosedTour(steps, 1);
        assertEquals(Map.of(1, 1, 2, 1, 3, 1, 4, 1), timesWalked(steps));
    }

    /** D6: the tour may start at any vertex of the map. */
    @Test
    void startsAndEndsAtTheChosenVertex() {
        List<RouteStep> steps = EulerCircuit.from(uses(MeshFixture.square()), 3);

        assertClosedTour(steps, 3);
    }

    /** D4, D6: each use is walked once, so a repeated segment is walked twice and keeps its mark. */
    @Test
    void everyUseIsWalkedOnce() {
        NavEdge[] path = MeshFixture.path();
        List<EdgeUse> uses = new ArrayList<>(uses(path));
        uses.add(new EdgeUse(path[0], true));
        uses.add(new EdgeUse(path[1], true));

        List<RouteStep> steps = EulerCircuit.from(uses, 1);

        assertEquals(4, steps.size());
        assertClosedTour(steps, 1);
        assertEquals(Map.of(1, 2, 2, 2), timesWalked(steps));
        assertEquals(2, (int) steps.stream().filter(RouteStep::repeated).count());
    }

    /** D6: the iterative version walks a long cycle without a StackOverflowError. */
    @Test
    void longCycleHasNoStackOverflow() {
        int n = 200_000;
        List<EdgeUse> uses = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            uses.add(new EdgeUse(edge(i, i, (i + 1) % n, 1), false));
        }

        List<RouteStep> steps = EulerCircuit.from(uses, 0);

        assertEquals(n, steps.size());
        assertEquals(0, steps.get(n - 1).toVertex());
    }

    /** No uses gives an empty tour. */
    @Test
    void noUsesGiveAnEmptyTour() {
        assertTrue(EulerCircuit.from(List.of(), 1).isEmpty());
    }

    /** Uses with odd vertices, or a start outside them, are refused. */
    @Test
    void oddVerticesOrUnknownStartAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> EulerCircuit.from(uses(MeshFixture.path()), 1));
        assertThrows(IllegalArgumentException.class, () -> EulerCircuit.from(uses(MeshFixture.square()), 9));
    }
}
