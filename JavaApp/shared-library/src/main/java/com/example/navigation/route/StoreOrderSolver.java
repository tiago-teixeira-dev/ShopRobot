package com.example.navigation.route;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Chooses the order of the stores of a sub-order over a distance matrix (USEI13).
 *
 * <p>The matrix has one row and one column per stop: 0 is the robot station, 1 to n − 2 are the stores and
 * n − 1 is the delivery spot. The route starts at the station, visits every store once and ends at the spot.
 * {@code Double.POSITIVE_INFINITY} means that two stops are not connected.</p>
 */
public final class StoreOrderSolver {

    /**
     * The most stores the exact method accepts: its table has 2^m × m distances (8 bytes each), which for 25 stores
     * is already about 6.7 GB. The real limit K (at most 30 seconds) is measured in #376 and is lower.
     */
    public static final int MAX_EXACT_STORES = 25;

    private static final double INF = Double.POSITIVE_INFINITY;

    private StoreOrderSolver() {
    }

    /**
     * Bytes of the table of the exact method for m stores: 2^m × m distances of 8 bytes (bug B1 of the QA: for 24
     * stores this is 3 GB, more than the default heap of a machine with 11 GB of RAM).
     *
     * @param stores the number of stores
     * @return the bytes of the table; 0 for no store; {@code Long.MAX_VALUE} above {@link #MAX_EXACT_STORES}
     */
    public static long exactTableBytes(int stores) {
        if (stores <= 0) {
            return 0;
        }
        if (stores > MAX_EXACT_STORES) {
            return Long.MAX_VALUE;
        }
        return (1L << stores) * stores * Double.BYTES;
    }

    /**
     * The shortest order of the stores (AC2), with the Held-Karp dynamic programming over the subsets of stores.
     *
     * <p>With m stores, {@code best[S][j]} is the length of the shortest route that starts at the station, visits
     * exactly the stores of the subset S and ends at store j (j in S). It is built from the smaller subsets:
     * {@code best[S ∪ {k}][k] = min over j of best[S][j] + d(j, k)}. The answer adds the way from the last store to
     * the spot. The subsets are the bits of an {@code int} (bit j = store j + 1), so the subsets are visited in
     * increasing order and every smaller subset is ready before it is used.</p>
     *
     * <p>Complexity: time O(2^m · m²), memory O(2^m · m). Trying every order would be O(m!): for 15 stores,
     * 15! ≈ 1.3 × 10¹² orders against 2^15 · 15² ≈ 7.4 × 10⁶ steps.</p>
     *
     * @param distances the distance matrix of the stops (n × n, n ≥ 2)
     * @return the shortest order, or empty if no route visits every store (AC6)
     * @throws IllegalArgumentException if the matrix is not square, has fewer than 2 stops, or has more than
     *                                  {@link #MAX_EXACT_STORES} stores
     */
    public static Optional<StoreOrder> optimal(double[][] distances) {
        int n = validate(distances);
        int m = n - 2;                                        // number of stores
        int spot = n - 1;
        if (m > MAX_EXACT_STORES) {
            throw new IllegalArgumentException("The exact method accepts at most " + MAX_EXACT_STORES
                    + " stores, not " + m + ".");
        }
        if (m == 0) {
            double direct = distances[0][spot];
            return direct == INF ? Optional.empty() : Optional.of(new StoreOrder(List.of(), direct, true));
        }

        // best[mask * m + j]: shortest route station → the stores of mask → store j (stop j + 1)
        int subsets = 1 << m;
        double[] best = new double[subsets * m];
        Arrays.fill(best, INF);
        for (int j = 0; j < m; j++) {
            best[(1 << j) * m + j] = distances[0][j + 1];
        }
        for (int mask = 1; mask < subsets; mask++) {
            for (int j = 0; j < m; j++) {
                double toJ = best[mask * m + j];
                if (toJ == INF) {
                    continue;                                 // j not in mask, or not reachable this way
                }
                for (int k = 0; k < m; k++) {
                    if ((mask & (1 << k)) != 0) {
                        continue;                             // k already visited
                    }
                    int cell = (mask | (1 << k)) * m + k;
                    double length = toJ + distances[j + 1][k + 1];
                    if (length < best[cell]) {
                        best[cell] = length;
                    }
                }
            }
        }

        // the last store: the one that gives the shortest route to the spot
        int full = subsets - 1;
        int last = -1;
        double total = INF;
        for (int j = 0; j < m; j++) {
            double length = best[full * m + j] + distances[j + 1][spot];
            if (length < total) {
                total = length;
                last = j;
            }
        }
        if (total == INF) {
            return Optional.empty();                          // some store or the spot cannot be reached (AC6)
        }
        return Optional.of(new StoreOrder(order(distances, best, m, last), total, true));
    }

    /**
     * Rebuilds the order from the table, from the last store back to the first: the store before j is the one
     * whose route plus the way to j gives exactly {@code best[mask][j]} (the same sum, so the same double).
     * This avoids a second table of 2^m · m "previous store" values.
     */
    private static List<Integer> order(double[][] distances, double[] best, int m, int last) {
        List<Integer> stores = new ArrayList<>(m);
        int mask = (1 << m) - 1;
        int j = last;
        while (true) {
            stores.add(j + 1);
            int previousMask = mask & ~(1 << j);
            if (previousMask == 0) {
                break;                                        // j was the first store after the station
            }
            int previous = -1;
            for (int i = 0; i < m && previous < 0; i++) {
                if ((previousMask & (1 << i)) != 0
                        && best[previousMask * m + i] + distances[i + 1][j + 1] == best[mask * m + j]) {
                    previous = i;
                }
            }
            mask = previousMask;
            j = previous;
        }
        Collections.reverse(stores);
        return stores;
    }

    /**
     * A good order of the stores, not always the shortest (AC2, above K stores): nearest neighbour, then 2-opt.
     *
     * <p><b>Nearest neighbour:</b> from the station, always go to the closest store not yet visited (the smaller
     * stop on a tie), then to the spot. <b>2-opt:</b> the route station → stores → spot is improved by reversing a
     * part of the stores, {@code a b … c e} → {@code a c … b e}, while some reversal makes it shorter. Only the two
     * joins change, so each reversal is checked in O(1): it pays off when d(a, c) + d(b, e) &lt; d(a, b) + d(c, e).
     * This needs the same distance both ways, which the matrix of USEI12 has (undirected graph).</p>
     *
     * <p>Complexity: nearest neighbour O(m²); each 2-opt pass O(m²) (all pairs of positions), repeated while it
     * improves, which in practice is a few passes. Memory O(m).</p>
     *
     * @param distances the distance matrix of the stops (n × n, n ≥ 2), the same distance both ways
     * @return an order that visits every store, or empty if no route visits every store (AC6)
     * @throws IllegalArgumentException if the matrix is not square or has fewer than 2 stops
     */
    public static Optional<StoreOrder> heuristic(double[][] distances) {
        int n = validate(distances);
        int spot = n - 1;

        // route[0] is the station, route[n - 1] the spot, route[1 .. n - 2] the stores in visiting order
        int[] route = new int[n];
        boolean[] visited = new boolean[n];
        int current = 0;
        for (int position = 1; position < spot; position++) {
            int next = -1;
            for (int store = 1; store < spot; store++) {
                if (!visited[store] && distances[current][store] < INF
                        && (next < 0 || distances[current][store] < distances[current][next])) {
                    next = store;
                }
            }
            if (next < 0) {
                return Optional.empty();                      // no store left can be reached (AC6)
            }
            visited[next] = true;
            route[position] = next;
            current = next;
        }
        route[spot] = spot;
        if (distances[current][spot] == INF) {
            return Optional.empty();                          // the spot cannot be reached (AC6)
        }

        twoOpt(distances, route);

        List<Integer> stores = new ArrayList<>(n - 2);
        double total = 0;
        for (int position = 1; position < n; position++) {
            total += distances[route[position - 1]][route[position]];
            if (position < spot) {
                stores.add(route[position]);
            }
        }
        return Optional.of(new StoreOrder(stores, total, false));
    }

    /**
     * Improves the route in place with 2-opt: reverses the stores at positions i to j while it shortens the route.
     * The station (position 0) and the spot (last position) never move.
     */
    private static void twoOpt(double[][] d, int[] route) {
        int last = route.length - 2;                          // position of the last store
        boolean improved = true;
        while (improved) {
            improved = false;
            for (int i = 1; i < last; i++) {
                for (int j = i + 1; j <= last; j++) {
                    int a = route[i - 1];
                    int b = route[i];
                    int c = route[j];
                    int e = route[j + 1];
                    double change = d[a][c] + d[b][e] - d[a][b] - d[c][e];
                    if (change < -1e-9) {                     // shorter by more than rounding errors
                        reverse(route, i, j);
                        improved = true;
                    }
                }
            }
        }
    }

    /** Reverses the positions i to j of the route. */
    private static void reverse(int[] route, int i, int j) {
        for (; i < j; i++, j--) {
            int swap = route[i];
            route[i] = route[j];
            route[j] = swap;
        }
    }

    /**
     * Checks the matrix.
     *
     * @param distances the distance matrix
     * @return the number of stops
     * @throws IllegalArgumentException if it is null, not square or has fewer than 2 stops
     */
    private static int validate(double[][] distances) {
        if (distances == null || distances.length < 2) {
            throw new IllegalArgumentException("The matrix needs at least the station and the delivery spot.");
        }
        int n = distances.length;
        for (double[] row : distances) {
            if (row == null || row.length != n) {
                throw new IllegalArgumentException("The distance matrix must be square.");
            }
        }
        return n;
    }
}
