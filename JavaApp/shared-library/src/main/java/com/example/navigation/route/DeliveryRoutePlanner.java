package com.example.navigation.route;

import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.navigation.NavEdge;
import com.example.navigation.NavLocation;
import com.example.navigation.NavSpace;
import com.example.navigation.NavVertex;
import com.example.navigation.NavigationGraph;
import com.example.navigation.reduced.ReducedNavigationGraph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.LongSupplier;

/**
 * Plans the delivery route of a sub-order (USEI13): from the robot station, through the main entrance of every
 * store of the sub-order, to the delivery spot.
 *
 * <p>The order of the stores is chosen with the distance matrix of USEI12: the shortest order up to K stores
 * (Held-Karp), a heuristic above K (AC2) or when the table of Held-Karp does not fit in the free memory (bug B1 of
 * the QA). The chosen order is then rebuilt on the detailed (reference) graph of
 * USEI11, vertex by vertex (AC5).</p>
 */
public final class DeliveryRoutePlanner {

    /**
     * K measured in #376 ({@code DeliveryRouteStudy}, AC3 and AC4): the largest number of stores for which the
     * shortest route was found for every one of 10 random sub-orders in at most 30 seconds, in the Small, Medium
     * and Large datasets (max heap 4 GB). With 24 stores the slowest took about 12 s; with 25 the table of
     * Held-Karp (6.4 GB) does not fit in the heap, so memory, not time, sets the limit.
     *
     * <p>K = 24 needs about 3.1 GB of heap for the table. With less free memory (QA #379, bug B1: 2.9 GB of heap,
     * where the real K was 23), {@link #usesExactMethod(int)} chooses the heuristic instead of stopping the
     * application with {@code OutOfMemoryError}.</p>
     */
    public static final int K = 24;

    /** Memory left free besides the table of Held-Karp: the graphs, the distance matrix and the route. */
    static final long MEMORY_MARGIN_BYTES = 64L * 1024 * 1024;

    /** Type of the spaces that are stores, in {@code spaces.csv}. */
    static final String STORE = "store";

    private final NavigationGraph navigation;
    private final ReducedNavigationGraph reduced;
    private final int k;
    /** Free heap in bytes, read before Held-Karp (bug B1); a fixed value in the tests. */
    private final LongSupplier freeMemory;
    /** The spaces of each vertex of the reference graph, ordered by id (for the spaces crossed, AC7). */
    private final Map<NavVertex, Set<String>> spacesOfVertex = new HashMap<>();

    /**
     * Creates a planner for a loaded network.
     *
     * @param navigation the navigation graph of USEI11
     * @param reduced    its reduced graph and distance matrix (USEI12)
     * @param k          up to this number of stores the shortest route is found; above it, a heuristic is used
     * @throws IllegalArgumentException if a graph is null or k is negative
     */
    public DeliveryRoutePlanner(NavigationGraph navigation, ReducedNavigationGraph reduced, int k) {
        this(navigation, reduced, k, DeliveryRoutePlanner::freeHeapBytes);
    }

    /**
     * Creates a planner that reads the free memory from {@code freeMemory} (used by the tests of bug B1).
     *
     * @param navigation the navigation graph of USEI11
     * @param reduced    its reduced graph and distance matrix (USEI12)
     * @param k          up to this number of stores the shortest route is found, if its table fits in memory
     * @param freeMemory the free heap in bytes
     * @throws IllegalArgumentException if a graph or {@code freeMemory} is null or k is negative
     */
    public DeliveryRoutePlanner(NavigationGraph navigation, ReducedNavigationGraph reduced, int k,
                                LongSupplier freeMemory) {
        if (navigation == null || reduced == null) {
            throw new IllegalArgumentException("Load the navigation graph first.");
        }
        if (k < 0) {
            throw new IllegalArgumentException("K cannot be negative: " + k);
        }
        if (freeMemory == null) {
            throw new IllegalArgumentException("The free memory is needed.");
        }
        this.navigation = navigation;
        this.reduced = reduced;
        this.k = k;
        this.freeMemory = freeMemory;
        for (NavSpace space : navigation.spaces()) {
            for (NavVertex vertex : navigation.verticesOf(space.id())) {
                spacesOfVertex.computeIfAbsent(vertex, v -> new TreeSet<>()).add(space.id());
            }
        }
    }

    /**
     * Plans the route of a sub-order.
     *
     * <p>Steps: (1) the stops: the station, the main entrance of each store and the spot; (2) their distance matrix,
     * read from USEI12 in O(1) per pair; (3) the order of the stores, exact up to K stores (if its table fits in memory, bug B1) and heuristic
     * otherwise;
     * (4) the route on the detailed graph, one shortest path (Dijkstra) between each two stops in a row.</p>
     *
     * @param stationId the location id of the robot station (e.g. {@code STATION_L-4})
     * @param storeIds  the space ids of the stores of the sub-order (e.g. {@code S0040}); repeated ids count once
     * @param spotId    the location id of the delivery spot (e.g. {@code DELIVERY_L-3})
     * @return the route, or the reason why none exists: a store that is not in the reference graph (unknown, or in a
     * part removed by USEI11) or has no main entrance (AC6)
     * @throws IllegalArgumentException if there is no store, a space of the reference graph is not a store, or an
     *                                  id is not a robot station or a delivery spot of the reference graph
     */
    public RouteResult plan(String stationId, List<String> storeIds, String spotId) {
        long start = System.nanoTime();
        NavLocation station = find(navigation.robotStations(), stationId, "robot station");
        NavLocation spot = find(navigation.deliverySpots(), spotId, "delivery spot");
        if (storeIds == null || storeIds.isEmpty()) {
            throw new IllegalArgumentException("A sub-order has at least one store.");
        }

        // 1. the stops: station, main entrance of each store (once), spot
        List<String> stores = new ArrayList<>(new LinkedHashSet<>(storeIds));
        List<NavVertex> stops = new ArrayList<>(stores.size() + 2);
        stops.add(navigation.vertex(station.vertexId()));
        for (String storeId : stores) {
            Optional<NavSpace> space = navigation.space(storeId);
            if (space.isEmpty()) {
                return RouteResult.none("The store " + storeId + " is not in the reference graph (unknown, or in a"
                        + " part of the mall that cannot be reached).");
            }
            if (!STORE.equals(space.get().type())) {
                throw new IllegalArgumentException(storeId + " is a " + space.get().type() + ", not a store.");
            }
            Optional<NavLocation> entrance = navigation.mainEntranceOf(storeId);
            if (entrance.isEmpty()) {
                return RouteResult.none("The store " + storeId + " has no main entrance in the reference graph.");
            }
            stops.add(navigation.vertex(entrance.get().vertexId()));
        }
        stops.add(navigation.vertex(spot.vertexId()));

        // 2. the distance matrix of the stops, from USEI12
        int n = stops.size();
        double[][] distances = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                distances[i][j] = reduced.distance(stops.get(i), stops.get(j));
                distances[j][i] = distances[i][j];
            }
        }

        // 3. the order of the stores (AC2)
        int m = stores.size();
        Optional<StoreOrder> order;
        if (usesExactMethod(m)) {
            try {
                order = StoreOrderSolver.optimal(distances);
            } catch (OutOfMemoryError e) {
                // the table did not fit after all (memory used by another thread): the heuristic, and the loaded
                // graph is kept (bug B1); the failed table was never created, so its memory is free again
                order = StoreOrderSolver.heuristic(distances);
            }
        } else {
            order = StoreOrderSolver.heuristic(distances);
        }
        if (order.isEmpty()) {
            return RouteResult.none("No route from " + stationId + " through every store to " + spotId
                    + ": some store or the delivery spot cannot be reached.");
        }

        // 4. the route on the detailed graph (AC5)
        List<String> storeOrder = new ArrayList<>(m);
        List<NavVertex> visits = new ArrayList<>(m + 2);
        visits.add(stops.get(0));
        for (int stop : order.get().stores()) {
            storeOrder.add(stores.get(stop - 1));
            visits.add(stops.get(stop));
        }
        visits.add(stops.get(n - 1));
        List<NavVertex> vertices = new ArrayList<>();
        vertices.add(visits.get(0));
        for (int i = 0; i + 1 < visits.size(); i++) {
            List<NavVertex> leg = shortestPath(navigation.referenceGraph(), visits.get(i), visits.get(i + 1));
            vertices.addAll(leg.subList(1, leg.size()));     // the first vertex is the end of the previous leg
        }

        double seconds = (System.nanoTime() - start) / 1e9;
        return RouteResult.found(new DeliveryRoute(storeOrder, vertices, spacesCrossed(vertices),
                order.get().distanceM(), seconds, order.get().optimal()));
    }

    /**
     * Whether the shortest order is found with the exact method (Held-Karp) for a sub-order with the given number of
     * stores: only up to K stores (AC2) and when its table ({@link StoreOrderSolver#exactTableBytes(int)}) plus a
     * margin fits in the free heap (bug B1). Otherwise the heuristic is used, so the application never stops.
     *
     * @param stores the number of stores of the sub-order
     * @return true for the exact method, false for the heuristic
     */
    public boolean usesExactMethod(int stores) {
        if (stores > Math.min(k, StoreOrderSolver.MAX_EXACT_STORES)) {
            return false;
        }
        long needed = StoreOrderSolver.exactTableBytes(stores) + MEMORY_MARGIN_BYTES;
        if (needed <= freeMemory.getAsLong()) {
            return true;
        }
        System.gc();                     // part of the used heap may be garbage not collected yet: look again
        return needed <= freeMemory.getAsLong();
    }

    /** The heap that can still be used: the maximum heap minus the heap in use. */
    static long freeHeapBytes() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.maxMemory() - (runtime.totalMemory() - runtime.freeMemory());
    }

    /**
     * The location with the given id.
     *
     * @throws IllegalArgumentException if there is none (unknown id, or a location of another kind)
     */
    private static NavLocation find(List<NavLocation> locations, String id, String kind) {
        for (NavLocation location : locations) {
            if (location.id().equals(id)) {
                return location;
            }
        }
        throw new IllegalArgumentException("Unknown " + kind + ": " + id);
    }

    /**
     * The spaces crossed, in order: the spaces of each segment walked ({@code space_id} and {@code other_space_id}
     * of {@code edges.csv}), each one written once while the route stays in it, and again when the route comes
     * back to it. For a segment between two spaces, the space the route is already in comes first.
     *
     * <p>The segments are used, not the vertices, because a vertex on the border of a corridor and a store belongs
     * to both: a route along the corridor would list the store at every border vertex it passes.</p>
     */
    private List<String> spacesCrossed(List<NavVertex> vertices) {
        Graph<NavVertex, NavEdge> graph = navigation.referenceGraph();
        List<String> spaces = new ArrayList<>();
        if (vertices.size() == 1) {                           // station, stores and spot at the same vertex
            spaces.addAll(spacesOfVertex.getOrDefault(vertices.get(0), Set.of()));
        }
        for (int i = 0; i + 1 < vertices.size(); i++) {
            List<String> ofSegment = new ArrayList<>(graph.edge(vertices.get(i), vertices.get(i + 1)).getWeight()
                    .spaceIds());
            if (!spaces.isEmpty() && ofSegment.remove(spaces.get(spaces.size() - 1))) {
                ofSegment.add(0, spaces.get(spaces.size() - 1));   // the space the route is in comes first
            }
            for (String space : ofSegment) {
                if (spaces.isEmpty() || !spaces.get(spaces.size() - 1).equals(space)) {
                    spaces.add(space);
                }
            }
        }
        return spaces;
    }

    /**
     * Shortest path between two vertices of the detailed graph (Dijkstra with a binary heap), stopping as soon as
     * the destination leaves the queue. Hash maps, because {@code key()} of the lesson graph is O(V).
     *
     * <p>Complexity: O((V + E) log V) in the worst case; it only explores the vertices closer than the
     * destination.</p>
     *
     * @return the vertices from {@code from} to {@code to}; only {@code from} if both are the same
     * @throws IllegalStateException if they are not connected (the matrix of USEI12 said they are)
     */
    static List<NavVertex> shortestPath(Graph<NavVertex, NavEdge> graph, NavVertex from, NavVertex to) {
        Map<NavVertex, Double> distance = new HashMap<>();
        Map<NavVertex, NavVertex> previous = new HashMap<>();
        Set<NavVertex> done = new HashSet<>();
        PriorityQueue<Reached> queue = new PriorityQueue<>(Comparator.comparingDouble(Reached::distanceM));
        distance.put(from, 0.0);
        queue.add(new Reached(from, 0.0));
        while (!queue.isEmpty()) {
            Reached next = queue.poll();
            NavVertex vertex = next.vertex();
            if (!done.add(vertex)) {
                continue;                                     // an older, longer entry of a vertex already done
            }
            if (vertex.equals(to)) {
                LinkedList<NavVertex> path = new LinkedList<>();
                for (NavVertex v = to; v != null; v = previous.get(v)) {
                    path.addFirst(v);
                }
                return path;
            }
            for (Edge<NavVertex, NavEdge> edge : graph.outgoingEdges(vertex)) {
                NavVertex neighbour = edge.getVDest();
                double length = next.distanceM() + edge.getWeight().distanceM();
                if (!done.contains(neighbour) && length < distance.getOrDefault(neighbour, Double.POSITIVE_INFINITY)) {
                    distance.put(neighbour, length);
                    previous.put(neighbour, vertex);
                    queue.add(new Reached(neighbour, length));
                }
            }
        }
        throw new IllegalStateException("No path from " + from + " to " + to + " in the detailed graph.");
    }

    /** A vertex in the queue of Dijkstra, with the length of the path found to it. */
    private record Reached(NavVertex vertex, double distanceM) {
    }
}
