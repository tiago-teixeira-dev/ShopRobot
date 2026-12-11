package com.example.navigation.cleaning;

import com.example.navigation.NavLocation;

import java.util.List;

/**
 * Night cleaning route of one space (USEI16, D8): the way from the station to the entrance, the closed tour
 * inside the space and the same way back.
 *
 * @param station  the robot station where the robot starts and ends
 * @param entrance the entrance of the space nearest to the station (AC2)
 * @param wayOut   steps from the station to the entrance
 * @param tour     steps of the closed tour inside the space (AC3)
 * @param wayBack  steps from the entrance back to the station: the way out reversed (AC2)
 */
public record CleaningRoute(NavLocation station, NavLocation entrance, List<RouteStep> wayOut,
                            List<RouteStep> tour, List<RouteStep> wayBack) {

    public CleaningRoute {
        wayOut = List.copyOf(wayOut);
        tour = List.copyOf(tour);
        wayBack = List.copyOf(wayBack);
    }

    /** Returns the length of the way out in metres. Complexity: O(n) steps. */
    public double wayOutLengthM() {
        throw new UnsupportedOperationException("Implemented in #399");
    }

    /** Returns the length of the tour inside the space in metres. Complexity: O(n) steps. */
    public double tourLengthM() {
        throw new UnsupportedOperationException("Implemented in #399");
    }

    /** Returns the length of the repeated steps of the tour in metres. Complexity: O(n) steps. */
    public double repeatedLengthM() {
        throw new UnsupportedOperationException("Implemented in #399");
    }

    /** Returns the number of repeated steps of the tour. Complexity: O(n) steps. */
    public int repeatedSteps() {
        throw new UnsupportedOperationException("Implemented in #399");
    }

    /** Returns the length of the way back in metres. Complexity: O(n) steps. */
    public double wayBackLengthM() {
        throw new UnsupportedOperationException("Implemented in #399");
    }

    /** Returns the total length of the route in metres. Complexity: O(n) steps. */
    public double totalLengthM() {
        throw new UnsupportedOperationException("Implemented in #399");
    }
}
