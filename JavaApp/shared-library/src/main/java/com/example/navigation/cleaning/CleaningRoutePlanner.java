package com.example.navigation.cleaning;

import com.example.navigation.NavLocation;
import com.example.navigation.NavVertex;
import com.example.navigation.NavigationGraph;

import java.util.ArrayList;
import java.util.List;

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
        if (nav.space(spaceId).isEmpty()) {
            throw new NoCleaningRouteException(String.format(UNKNOWN_SPACE, spaceId));
        }
        NavLocation station = stationOf(nav, stationId);
        SpaceMesh mesh = SpaceMesh.of(nav.internalMapOf(spaceId));
        if (mesh.edges().isEmpty()) {
            throw new NoCleaningRouteException(String.format(NO_SEGMENTS, spaceId));
        }
        List<NavLocation> entrances = nav.entrancesOf(spaceId);
        if (entrances.isEmpty()) {
            throw new NoCleaningRouteException(String.format(NO_ENTRANCE, spaceId));
        }
        EntranceAccess access;
        try {
            access = nearestEntrance(nav, station, entrances);
        } catch (IllegalArgumentException e) {
            // No entrance of the space is reached from the station (an entrance outside the reference graph)
            throw new NoCleaningRouteException(String.format(NO_ENTRANCE, spaceId));
        }
        if (!mesh.isConnected() || !touchesSegments(mesh, nav.vertex(access.entrance().vertexId()))) {
            throw new NoCleaningRouteException(String.format(NOT_CONNECTED, spaceId));
        }
        List<RouteStep> tour = EulerCircuit.from(Eulerizer.eulerize(mesh), access.entrance().vertexId());
        return new CleaningRoute(station, access.entrance(), access.wayOut(), tour, access.wayBack());
    }

    /**
     * Returns the entrance nearest to the station on the reference graph (ties: smaller vertex id, then smaller
     * location id), the way to it and the same way back (AC2, D1). Refuses an empty list or entrances that are
     * not reached. Complexity: O((V + E) log V + n), n entrances.
     */
    public static EntranceAccess nearestEntrance(NavigationGraph nav, NavLocation station,
                                                 List<NavLocation> entrances) {
        ShortestPaths paths = ShortestPaths.from(nav.referenceGraph(), nav.vertex(station.vertexId()));
        NavLocation best = null;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (NavLocation entrance : entrances) {
            double distance = paths.distanceTo(nav.vertex(entrance.vertexId()));
            if (distance < bestDistance || distance == bestDistance && distance < Double.POSITIVE_INFINITY
                    && isBefore(entrance, best)) {
                best = entrance;
                bestDistance = distance;
            }
        }
        if (best == null) {
            throw new IllegalArgumentException("no entrance is reached from " + station.id());
        }
        List<RouteStep> wayOut = paths.stepsTo(nav.vertex(best.vertexId()), false);
        return new EntranceAccess(best, wayOut, reversed(wayOut));
    }

    /** True if the entrance vertex has segments of the space, so the robot can start the tour there. Complexity: O(1). */
    private static boolean touchesSegments(SpaceMesh mesh, NavVertex entrance) {
        return entrance != null && mesh.graph().validVertex(entrance) && mesh.graph().outDegree(entrance) > 0;
    }

    /** Returns the robot station with that id, or throws the reason of D7. Complexity: O(L) locations. */
    private static NavLocation stationOf(NavigationGraph nav, String stationId) {
        for (NavLocation location : nav.robotStations()) {
            if (location.id().equals(stationId)) {
                return location;
            }
        }
        throw new NoCleaningRouteException(String.format(UNKNOWN_STATION, stationId));
    }

    /** Tells if the entrance wins the tie against the best one so far (D1). Complexity: O(1). */
    private static boolean isBefore(NavLocation entrance, NavLocation best) {
        if (entrance.vertexId() != best.vertexId()) {
            return entrance.vertexId() < best.vertexId();
        }
        return entrance.id().compareTo(best.id()) < 0;
    }

    /** Returns the same steps walked backwards. Complexity: O(n) steps. */
    private static List<RouteStep> reversed(List<RouteStep> steps) {
        List<RouteStep> back = new ArrayList<>();
        for (int i = steps.size() - 1; i >= 0; i--) {
            RouteStep step = steps.get(i);
            back.add(new RouteStep(step.toVertex(), step.fromVertex(), step.edge(), step.repeated()));
        }
        return back;
    }
}
