package com.example.navigation.route;

import java.util.Optional;

/**
 * Chooses the order of the stores of a sub-order over a distance matrix (USEI13).
 *
 * <p>The matrix has one row and one column per stop: 0 is the robot station, 1 to n − 2 are the stores and
 * n − 1 is the delivery spot. The route starts at the station, visits every store once and ends at the spot.
 * {@code Double.POSITIVE_INFINITY} means that two stops are not connected.</p>
 */
public final class StoreOrderSolver {

    private StoreOrderSolver() {
    }

    /**
     * The shortest order of the stores (AC2), with the Held-Karp dynamic programming over the subsets of stores.
     *
     * @param distances the distance matrix of the stops (n × n, n ≥ 2)
     * @return the shortest order, or empty if no route visits every store (AC6)
     * @throws IllegalArgumentException if the matrix is not square, has fewer than 2 stops, or has too many stores
     *                                  for the exact method
     */
    public static Optional<StoreOrder> optimal(double[][] distances) {
        throw new UnsupportedOperationException("USEI13 in progress: implemented in #373");
    }

    /**
     * A good order of the stores, not always the shortest (AC2, above K stores): nearest neighbour, then 2-opt.
     *
     * @param distances the distance matrix of the stops (n × n, n ≥ 2)
     * @return an order that visits every store, or empty if no route visits every store (AC6)
     * @throws IllegalArgumentException if the matrix is not square or has fewer than 2 stops
     */
    public static Optional<StoreOrder> heuristic(double[][] distances) {
        throw new UnsupportedOperationException("USEI13 in progress: implemented in #374");
    }
}
