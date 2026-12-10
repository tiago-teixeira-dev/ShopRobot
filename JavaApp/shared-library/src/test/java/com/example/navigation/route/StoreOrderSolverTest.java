package com.example.navigation.route;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * USEI13: the order of the stores over a distance matrix (lengths in metres).
 *
 * <p>Stop 0 is the robot station, the last stop is the delivery spot and the stops in between are the stores.</p>
 *
 * <p>The main example puts the stops on a line (position in metres):</p>
 * <pre>
 *   store 2    station   store 1             store 3   spot
 *     -2          0         1                    5        6
 * </pre>
 * <p>The shortest route goes back to store 2 first: 0 → -2 → 1 → 5 → 6 = 2 + 3 + 4 + 1 = 10 m (order 2, 1, 3).
 * The nearest neighbour goes to store 1 first and gets 1 + 3 + 7 + 1 = 12 m; 2-opt then reverses stores 1 and 2
 * and gets 10 m.</p>
 *
 * <p>Written first (TDD) in #372; each test is enabled by the sub-issue that implements it.</p>
 */
class StoreOrderSolverTest {

    private static final double DELTA = 1e-9;
    private static final double INF = Double.POSITIVE_INFINITY;

    // ---------------------------------------------------------------- helpers

    /** Matrix of stops on a line: the distance is the difference of the positions. */
    private static double[][] line(double... positions) {
        int n = positions.length;
        double[][] d = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                d[i][j] = Math.abs(positions[i] - positions[j]);
            }
        }
        return d;
    }

    /** The main example of the class comment. */
    private static double[][] example() {
        return line(0, 1, -2, 5, 6);
    }

    /** Matrix of n random points in a 100 m × 100 m square (straight-line distances). */
    private static double[][] randomPoints(Random random, int n) {
        double[] x = new double[n];
        double[] y = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = random.nextDouble() * 100;
            y[i] = random.nextDouble() * 100;
        }
        double[][] d = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                d[i][j] = Math.hypot(x[i] - x[j], y[i] - y[j]);
            }
        }
        return d;
    }

    /** Length of the route station → stores (in this order) → spot. */
    private static double length(double[][] d, List<Integer> stores) {
        int previous = 0;
        double total = 0;
        for (int store : stores) {
            total += d[previous][store];
            previous = store;
        }
        return total + d[previous][d.length - 1];
    }

    /** Shortest route by trying every order of the stores (only for small tests). */
    private static double bruteForce(double[][] d) {
        List<Integer> stores = new ArrayList<>();
        for (int s = 1; s < d.length - 1; s++) {
            stores.add(s);
        }
        return bruteForce(d, new ArrayList<>(), stores);
    }

    private static double bruteForce(double[][] d, List<Integer> chosen, List<Integer> left) {
        if (left.isEmpty()) {
            return length(d, chosen);
        }
        double best = INF;
        for (int i = 0; i < left.size(); i++) {
            List<Integer> nextLeft = new ArrayList<>(left);
            chosen.add(nextLeft.remove(i));
            best = Math.min(best, bruteForce(d, chosen, nextLeft));
            chosen.remove(chosen.size() - 1);
        }
        return best;
    }

    /** Checks that the order visits every store exactly once and that its length is right. */
    private static void assertValidOrder(double[][] d, StoreOrder order) {
        int stores = d.length - 2;
        assertEquals(stores, order.stores().size(), "every store once: " + order.stores());
        Set<Integer> expected = new HashSet<>();
        for (int s = 1; s <= stores; s++) {
            expected.add(s);
        }
        assertEquals(expected, new HashSet<>(order.stores()), "the stores 1 to n - 2");
        assertEquals(length(d, order.stores()), order.distanceM(), 1e-6, "length of " + order.stores());
    }

    // ---------------------------------------------------------------- exact method (#373)

    @Test
    @Disabled("USEI13 in progress: enabled in #373")
    @DisplayName("AC2 Given the example, when the shortest order is found, then 2, 1, 3 with 10 m")
    void givenExample_whenOptimal_thenShortestOrder() {
        StoreOrder order = StoreOrderSolver.optimal(example()).orElseThrow();

        assertEquals(List.of(2, 1, 3), order.stores());
        assertEquals(10.0, order.distanceM(), DELTA);
        assertTrue(order.optimal());
    }

    @Test
    @Disabled("USEI13 in progress: enabled in #373")
    @DisplayName("Given no store, when the shortest order is found, then station straight to the spot")
    void givenNoStore_whenOptimal_thenStationToSpot() {
        StoreOrder order = StoreOrderSolver.optimal(line(0, 4)).orElseThrow();

        assertEquals(List.of(), order.stores());
        assertEquals(4.0, order.distanceM(), DELTA);
    }

    @Test
    @Disabled("USEI13 in progress: enabled in #373")
    @DisplayName("Given one store, when the shortest order is found, then station, store, spot")
    void givenOneStore_whenOptimal_thenThroughTheStore() {
        StoreOrder order = StoreOrderSolver.optimal(line(0, -3, 4)).orElseThrow();

        assertEquals(List.of(1), order.stores());
        assertEquals(3.0 + 7.0, order.distanceM(), DELTA);
    }

    @Test
    @Disabled("USEI13 in progress: enabled in #373")
    @DisplayName("AC2 Given 40 random sets of up to 7 stores, when the shortest order is found, then it equals trying every order")
    void givenRandomStores_whenOptimal_thenSameAsEveryOrder() {
        Random random = new Random(13);                     // fixed seed: the same sets every run
        for (int test = 0; test < 40; test++) {
            int stores = test % 8;
            double[][] d = randomPoints(random, stores + 2);

            StoreOrder order = StoreOrderSolver.optimal(d).orElseThrow();

            assertValidOrder(d, order);
            assertEquals(bruteForce(d), order.distanceM(), 1e-6, "set " + test + " with " + stores + " stores");
            assertTrue(order.optimal());
        }
    }

    @Test
    @Disabled("USEI13 in progress: enabled in #373")
    @DisplayName("AC6 Given a store in another part of the graph, when the shortest order is found, then no route")
    void givenUnreachableStore_whenOptimal_thenNoRoute() {
        double[][] d = example();
        for (int i = 0; i < d.length; i++) {
            if (i != 2) {
                d[i][2] = INF;                              // store 2 cannot be reached
                d[2][i] = INF;
            }
        }

        assertEquals(Optional.empty(), StoreOrderSolver.optimal(d));
    }

    @Test
    @Disabled("USEI13 in progress: enabled in #373")
    @DisplayName("AC6 Given a spot in another part of the graph and no store, when the shortest order is found, then no route")
    void givenUnreachableSpot_whenOptimal_thenNoRoute() {
        double[][] d = {{0, INF}, {INF, 0}};

        assertEquals(Optional.empty(), StoreOrderSolver.optimal(d));
    }

    @Test
    @Disabled("USEI13 in progress: enabled in #373")
    @DisplayName("Given a wrong matrix or too many stores, when the shortest order is found, then refused")
    void givenWrongMatrix_whenOptimal_thenRefused() {
        assertThrows(IllegalArgumentException.class, () -> StoreOrderSolver.optimal(null));
        assertThrows(IllegalArgumentException.class, () -> StoreOrderSolver.optimal(new double[][]{{0}}),
                "at least the station and the spot");
        assertThrows(IllegalArgumentException.class, () -> StoreOrderSolver.optimal(new double[][]{{0, 1}, {1}}),
                "not square");
        assertThrows(IllegalArgumentException.class, () -> StoreOrderSolver.optimal(randomPoints(new Random(1), 42)),
                "40 stores: 2^40 subsets do not fit in memory");
    }

    // ---------------------------------------------------------------- heuristic (#374)

    @Test
    @Disabled("USEI13 in progress: enabled in #374")
    @DisplayName("AC2 Given the example, when the heuristic is used, then 2-opt corrects the nearest neighbour: 10 m, approximate")
    void givenExample_whenHeuristic_thenTwoOptImprovesTheNearestNeighbour() {
        StoreOrder order = StoreOrderSolver.heuristic(example()).orElseThrow();

        assertEquals(List.of(2, 1, 3), order.stores());
        assertEquals(10.0, order.distanceM(), DELTA);
        assertFalse(order.optimal(), "the heuristic never says that its route is the shortest");
    }

    @Test
    @Disabled("USEI13 in progress: enabled in #374")
    @DisplayName("AC2 Given 40 random sets of up to 7 stores, when the heuristic is used, then every store once and never shorter than the optimum")
    void givenRandomStores_whenHeuristic_thenValidAndNotShorterThanTheOptimum() {
        Random random = new Random(13);
        for (int test = 0; test < 40; test++) {
            double[][] d = randomPoints(random, test % 8 + 2);

            StoreOrder order = StoreOrderSolver.heuristic(d).orElseThrow();

            assertValidOrder(d, order);
            assertTrue(order.distanceM() >= bruteForce(d) - 1e-6, "set " + test);
        }
    }

    @Test
    @Disabled("USEI13 in progress: enabled in #374")
    @DisplayName("AC2 Given 60 stores, when the heuristic is used, then a route that visits every store in less than 2 s")
    void givenManyStores_whenHeuristic_thenFast() {
        double[][] d = randomPoints(new Random(60), 62);

        StoreOrder order = assertTimeoutPreemptively(Duration.ofSeconds(2),
                () -> StoreOrderSolver.heuristic(d).orElseThrow());

        assertValidOrder(d, order);
    }

    @Test
    @Disabled("USEI13 in progress: enabled in #374")
    @DisplayName("AC6 Given a store in another part of the graph, when the heuristic is used, then no route")
    void givenUnreachableStore_whenHeuristic_thenNoRoute() {
        double[][] d = example();
        for (int i = 0; i < d.length; i++) {
            if (i != 3) {
                d[i][3] = INF;
                d[3][i] = INF;
            }
        }

        assertEquals(Optional.empty(), StoreOrderSolver.heuristic(d));
    }

    @Test
    @Disabled("USEI13 in progress: enabled in #374")
    @DisplayName("Given a wrong matrix, when the heuristic is used, then refused")
    void givenWrongMatrix_whenHeuristic_thenRefused() {
        assertThrows(IllegalArgumentException.class, () -> StoreOrderSolver.heuristic(null));
        assertThrows(IllegalArgumentException.class, () -> StoreOrderSolver.heuristic(new double[][]{{0}}));
        assertThrows(IllegalArgumentException.class, () -> StoreOrderSolver.heuristic(new double[][]{{0, 1}, {1}}));
    }
}
