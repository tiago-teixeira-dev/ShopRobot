package com.example.navigation.route;

import com.example.navigation.NavVertex;

import java.util.List;

/**
 * A delivery route of a sub-order on the detailed graph (USEI13, AC5 and AC7).
 *
 * @param storeOrder the ids of the stores (spaces), in the order they are visited
 * @param vertices   every vertex of the detailed graph crossed, in order, from the station to the delivery spot
 * @param spaces     the spaces crossed, in order (a space is listed again when the route comes back to it)
 * @param distanceM  the total length of the route, in metres
 * @param seconds    the computation time, in seconds
 * @param optimal    true if it is the shortest route, false if it is an approximation
 */
public record DeliveryRoute(List<String> storeOrder, List<NavVertex> vertices, List<String> spaces,
                            double distanceM, double seconds, boolean optimal) {

    /** Keeps unmodifiable copies of the lists. */
    public DeliveryRoute {
        storeOrder = List.copyOf(storeOrder);
        vertices = List.copyOf(vertices);
        spaces = List.copyOf(spaces);
    }
}
