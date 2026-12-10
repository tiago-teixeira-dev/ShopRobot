package com.example.navigation.route;

import java.util.Objects;
import java.util.Optional;

/**
 * The answer of {@link DeliveryRoutePlanner}: a route, or the reason why no route exists (USEI13, AC6).
 *
 * @param route         the route, or null if none exists
 * @param noRouteReason why no route exists, or null if a route was found
 */
public record RouteResult(DeliveryRoute route, String noRouteReason) {

    /** Exactly one of the two values is given. */
    public RouteResult {
        if ((route == null) == (noRouteReason == null)) {
            throw new IllegalArgumentException("Give either a route or the reason why there is none.");
        }
    }

    /**
     * A route was found.
     *
     * @param route the route
     * @return the result with the route
     */
    public static RouteResult found(DeliveryRoute route) {
        return new RouteResult(Objects.requireNonNull(route), null);
    }

    /**
     * No route exists (AC6).
     *
     * @param reason why, for the System Operator
     * @return the result with the reason
     */
    public static RouteResult none(String reason) {
        return new RouteResult(null, Objects.requireNonNull(reason));
    }

    /** @return the route, or empty if no route exists */
    public Optional<DeliveryRoute> optionalRoute() {
        return Optional.ofNullable(route);
    }
}
