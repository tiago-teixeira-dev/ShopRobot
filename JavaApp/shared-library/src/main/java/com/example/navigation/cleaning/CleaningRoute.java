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
        return lengthOf(wayOut);
    }

    /** Returns the length of the tour inside the space in metres. Complexity: O(n) steps. */
    public double tourLengthM() {
        return lengthOf(tour);
    }

    /** Returns the length of the repeated steps of the tour in metres. Complexity: O(n) steps. */
    public double repeatedLengthM() {
        double length = 0;
        for (RouteStep step : tour) {
            if (step.repeated()) {
                length += step.lengthM();
            }
        }
        return length;
    }

    /** Returns the number of repeated steps of the tour. Complexity: O(n) steps. */
    public int repeatedSteps() {
        int count = 0;
        for (RouteStep step : tour) {
            if (step.repeated()) {
                count++;
            }
        }
        return count;
    }

    /** Returns the length of the way back in metres. Complexity: O(n) steps. */
    public double wayBackLengthM() {
        return lengthOf(wayBack);
    }

    /** Returns the total length of the route in metres. Complexity: O(n) steps. */
    public double totalLengthM() {
        return lengthOf(wayOut) + lengthOf(tour) + lengthOf(wayBack);
    }

    /** Returns the sum of the lengths of the steps in metres. Complexity: O(n) steps. */
    private static double lengthOf(List<RouteStep> steps) {
        double length = 0;
        for (RouteStep step : steps) {
            length += step.lengthM();
        }
        return length;
    }
}
