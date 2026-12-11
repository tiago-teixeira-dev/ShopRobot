package com.example.navigation.cleaning;

import com.example.navigation.NavLocation;

import java.util.List;

/**
 * How the robot reaches the space (USEI16, AC2, D1): the nearest entrance, the way from the station to it and the
 * same way back.
 *
 * @param entrance the entrance of the space nearest to the station
 * @param wayOut   steps from the station to the entrance
 * @param wayBack  steps from the entrance to the station: the way out reversed
 */
public record EntranceAccess(NavLocation entrance, List<RouteStep> wayOut, List<RouteStep> wayBack) {

    public EntranceAccess {
        wayOut = List.copyOf(wayOut);
        wayBack = List.copyOf(wayBack);
    }

    /** Returns the length of one way in metres. Complexity: O(n) steps. */
    public double lengthM() {
        double length = 0;
        for (RouteStep step : wayOut) {
            length += step.lengthM();
        }
        return length;
    }
}
