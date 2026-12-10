package com.example.navigation.route;

import java.util.List;

/**
 * An order of the stores of a sub-order, found over a distance matrix (USEI13).
 *
 * <p>The stops of the matrix are numbered: 0 is the robot station, 1 to n − 2 are the stores and n − 1 is the
 * delivery spot. {@code stores} lists the store stops in the order they are visited.</p>
 *
 * @param stores    the store stops (1 to n − 2), in the order they are visited
 * @param distanceM the length of the route station → stores → delivery spot, in metres
 * @param optimal   true if it is the shortest route (exact method), false if it is an approximation (heuristic)
 */
public record StoreOrder(List<Integer> stores, double distanceM, boolean optimal) {

    /** Keeps an unmodifiable copy of the stores. */
    public StoreOrder {
        stores = List.copyOf(stores);
    }
}
