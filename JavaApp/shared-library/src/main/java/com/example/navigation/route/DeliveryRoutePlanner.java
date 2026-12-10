package com.example.navigation.route;

import com.example.navigation.NavigationGraph;
import com.example.navigation.reduced.ReducedNavigationGraph;

import java.util.List;

/**
 * Plans the delivery route of a sub-order (USEI13): from the robot station, through the main entrance of every
 * store of the sub-order, to the delivery spot.
 *
 * <p>The order of the stores is chosen with the distance matrix of USEI12: the shortest order up to K stores
 * (Held-Karp), a heuristic above K (AC2). The chosen order is then rebuilt on the detailed (reference) graph of
 * USEI11, vertex by vertex (AC5).</p>
 */
public final class DeliveryRoutePlanner {

    /**
     * Creates a planner for a loaded network.
     *
     * @param navigation the navigation graph of USEI11
     * @param reduced    its reduced graph and distance matrix (USEI12)
     * @param k          up to this number of stores the shortest route is found; above it, a heuristic is used
     * @throws IllegalArgumentException if a graph is null or k is negative
     */
    public DeliveryRoutePlanner(NavigationGraph navigation, ReducedNavigationGraph reduced, int k) {
        throw new UnsupportedOperationException("USEI13 in progress: implemented in #375");
    }

    /**
     * Plans the route of a sub-order.
     *
     * @param stationId the location id of the robot station (e.g. {@code STATION_L-4})
     * @param storeIds  the space ids of the stores of the sub-order (e.g. {@code S0040}); repeated ids count once
     * @param spotId    the location id of the delivery spot (e.g. {@code DELIVERY_L-3})
     * @return the route, or the reason why none exists (a store whose main entrance cannot be reached, AC6)
     * @throws IllegalArgumentException if there is no store, or an id is not a robot station, a store or a
     *                                  delivery spot of the network
     */
    public RouteResult plan(String stationId, List<String> storeIds, String spotId) {
        throw new UnsupportedOperationException("USEI13 in progress: implemented in #375");
    }
}
