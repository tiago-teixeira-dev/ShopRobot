package com.example.navigation.cleaning;

import com.example.navigation.NavigationGraph;

/**
 * Plans the night cleaning route of one space for one robot (USEI16): the nearest entrance from the station,
 * the map of the space made Eulerian, the closed tour and the way back.
 */
public final class CleaningRoutePlanner {

    // Reasons of D7, checked in this order (spaces and stations outside the reference graph are unknown).
    public static final String UNKNOWN_SPACE = "The space %s does not exist.";
    public static final String UNKNOWN_STATION = "%s is not a robot station.";
    public static final String NO_SEGMENTS = "The space %s has no segments to clean.";
    public static final String NO_ENTRANCE = "The space %s has no entrance.";
    public static final String NOT_CONNECTED = "The map of %s is not connected, so one robot cannot clean it.";

    private CleaningRoutePlanner() {
    }

    /**
     * Returns the cleaning route of the space from the station on the reference graph, or throws
     * {@link NoCleaningRouteException} with the reason when there is none (D7). The graph is not changed.
     * Complexity: O((V + E) log V + k (Vs + Es) log Vs).
     */
    public static CleaningRoute plan(NavigationGraph nav, String spaceId, String stationId) {
        throw new UnsupportedOperationException("Implemented in #397, #398 and #399");
    }
}
