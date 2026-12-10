package com.example.navigation;

import com.example.graph.Algorithms;
import com.example.graph.Edge;
import com.example.graph.Graph;
import com.example.graph.map.MapGraph;
import com.example.navigation.NavigationData.EdgeRecord;
import com.example.navigation.NavigationData.VertexSpace;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * The three-dimensional navigation graph of the mall (USEI11) and everything attached to it.
 *
 * <p>It is an undirected {@code Graph<NavVertex, NavEdge>} of the ESINF lessons ({@link MapGraph}). Each vertex
 * is a point of the mall with its level; each edge is a walkable segment whose weight is a {@link NavEdge}
 * (length, kind and spaces). Two graphs are kept:</p>
 * <ul>
 *   <li>{@link #originalGraph()}: everything that was read, possibly in several separate parts;</li>
 *   <li>{@link #referenceGraph()}: only the largest part. This is the map that every other planning feature
 *       uses (AC9). The spaces, vertices, locations and queries of this class refer to it.</li>
 * </ul>
 *
 * <p>A vertex <b>belongs to a space</b> when it is listed in {@code vertex_spaces.csv}. A space <b>touches</b> a
 * vertex when it belongs to it, when a location of the space is there, or when a segment that lists the space
 * ends there. The space stays in the
 * reference graph when it touches at least one vertex of the largest part; this is what keeps every link
 * of the removed parts out and no link broken (AC7).</p>
 */
public final class NavigationGraph {

    private final Graph<NavVertex, NavEdge> original;
    private final Graph<NavVertex, NavEdge> reference;
    private final List<DataIssue> issues;
    private final List<ComponentInfo> components;
    private final List<String> unreachableSpaces;
    private final RemovalReport removal;

    // Everything below refers to the reference graph only.
    private final List<NavEdge> connections;
    private final Map<String, NavSpace> spaces;
    private final Map<Integer, NavVertex> vertices;
    private final Map<String, Set<NavVertex>> verticesBySpace;
    private final Map<Integer, Set<String>> spacesByVertex;
    private final Map<String, List<NavEdge>> horizontalEdgesBySpace;
    private final Map<String, Set<String>> spacesLinkedByEdges;
    private final List<NavLocation> locations;

    private NavigationGraph(Graph<NavVertex, NavEdge> original, Graph<NavVertex, NavEdge> reference,
                            List<DataIssue> issues, List<ComponentInfo> components, List<String> unreachableSpaces,
                            RemovalReport removal, List<NavEdge> connections,
                            Map<String, NavSpace> spaces, Map<Integer, NavVertex> vertices,
                            Map<String, Set<NavVertex>> verticesBySpace, List<NavLocation> locations) {
        this.original = original;
        this.reference = reference;
        this.issues = issues;
        this.components = components;
        this.unreachableSpaces = unreachableSpaces;
        this.removal = removal;
        this.connections = connections;
        this.spaces = spaces;
        this.vertices = vertices;
        this.verticesBySpace = verticesBySpace;
        this.locations = locations;

        this.spacesByVertex = new HashMap<>();
        verticesBySpace.forEach((space, members) -> {
            for (NavVertex vertex : members) {
                spacesByVertex.computeIfAbsent(vertex.id(), k -> new TreeSet<>()).add(space);
            }
        });
        this.horizontalEdgesBySpace = new HashMap<>();
        this.spacesLinkedByEdges = new HashMap<>();
        for (NavEdge edge : connections) {
            for (String space : edge.spaceIds()) {
                if (edge.kind() != EdgeKind.BETWEEN_LEVELS) {
                    horizontalEdgesBySpace.computeIfAbsent(space, k -> new ArrayList<>()).add(edge);
                }
                if (edge.kind() != EdgeKind.INSIDE_SPACE) {
                    for (String other : edge.spaceIds()) {
                        if (!other.equals(space)) {
                            spacesLinkedByEdges.computeIfAbsent(space, k -> new TreeSet<>()).add(other);
                        }
                    }
                }
            }
        }
    }

    // ================================================================== building (#356, #357)

    /**
     * Builds the graph from the rows read from the five files.
     *
     * <p>Complexity: O(V + E) for the graph and the parts, plus O(S x V_s) for the spaces; the sort of the parts
     * is O(P log P) with P the number of parts.</p>
     *
     * @param data the valid rows and the problems found while reading them
     * @return the original graph, the parts, and the reference graph with the largest part
     */
    public static NavigationGraph from(NavigationData data) {
        List<DataIssue> issues = new ArrayList<>(data.issues());

        Map<Integer, NavVertex> allVertices = new LinkedHashMap<>();
        for (NavVertex vertex : data.vertices()) {
            allVertices.put(vertex.id(), vertex);
        }

        List<NavEdge> allConnections = mergeSegments(data.edges(), issues);

        Graph<NavVertex, NavEdge> original = new MapGraph<>(false);
        for (NavVertex vertex : allVertices.values()) {
            original.addVertex(vertex);
        }
        for (NavEdge edge : allConnections) {
            original.addEdge(allVertices.get(edge.vertexA()), allVertices.get(edge.vertexB()), edge);
        }

        // --- the connected parts, largest first (AC6)
        Map<Integer, Integer> partOf = new HashMap<>();
        List<ComponentInfo> infos = new ArrayList<>();
        List<Set<Integer>> partVertices = new ArrayList<>();
        sortedParts(original, partOf, infos, partVertices, data.locations());

        // --- which spaces touch which vertices
        Map<String, Set<Integer>> belongs = new LinkedHashMap<>();
        Map<String, Set<Integer>> touches = new LinkedHashMap<>();
        for (VertexSpace row : data.vertexSpaces()) {
            belongs.computeIfAbsent(row.spaceId(), k -> new HashSet<>()).add(row.vertexId());
        }
        belongs.forEach((space, members) -> touches.computeIfAbsent(space, k -> new HashSet<>()).addAll(members));
        for (NavLocation location : data.locations()) {
            touches.computeIfAbsent(location.spaceId(), k -> new HashSet<>()).add(location.vertexId());
        }
        for (NavEdge edge : allConnections) {
            for (String space : edge.spaceIds()) {
                touches.computeIfAbsent(space, k -> new HashSet<>()).add(edge.vertexA());
                touches.get(space).add(edge.vertexB());
            }
        }

        // --- spaces no robot station can reach (AC6)
        Set<Integer> partsWithStation = new HashSet<>();
        for (NavLocation location : data.locations()) {
            if (location.type() == LocationType.ROBOT_STATION) {
                partsWithStation.add(partOf.get(location.vertexId()));
            }
        }
        List<String> unreachable = new ArrayList<>();
        for (NavSpace space : data.spaces()) {
            boolean reachable = false;
            for (int vertexId : touches.getOrDefault(space.id(), Set.of())) {
                if (partsWithStation.contains(partOf.get(vertexId))) {
                    reachable = true;
                    break;
                }
            }
            if (!reachable) {
                unreachable.add(space.id());
            }
        }

        // --- keep the largest part and nothing else (AC7)
        Set<Integer> kept = partVertices.isEmpty() ? Set.of() : partVertices.get(0);

        Graph<NavVertex, NavEdge> reference = new MapGraph<>(false);
        Map<Integer, NavVertex> keptVertices = new LinkedHashMap<>();
        for (NavVertex vertex : allVertices.values()) {
            if (kept.contains(vertex.id())) {
                reference.addVertex(vertex);
                keptVertices.put(vertex.id(), vertex);
            }
        }
        List<NavEdge> keptConnections = new ArrayList<>();
        for (NavEdge edge : allConnections) {
            if (kept.contains(edge.vertexA())) { // both ends are in the same part
                reference.addEdge(keptVertices.get(edge.vertexA()), keptVertices.get(edge.vertexB()), edge);
                keptConnections.add(edge);
            }
        }

        Map<String, NavSpace> keptSpaces = new LinkedHashMap<>();
        Map<String, Set<NavVertex>> keptVerticesBySpace = new HashMap<>();
        for (NavSpace space : data.spaces()) {
            boolean touchesKept = false;
            for (int vertexId : touches.getOrDefault(space.id(), Set.of())) {
                if (kept.contains(vertexId)) {
                    touchesKept = true;
                    break;
                }
            }
            if (touchesKept) {
                keptSpaces.put(space.id(), space);
                Set<NavVertex> members = new TreeSet<>(Comparator.comparingInt(NavVertex::id));
                for (int vertexId : belongs.getOrDefault(space.id(), Set.of())) {
                    if (kept.contains(vertexId)) {
                        members.add(keptVertices.get(vertexId));
                    }
                }
                keptVerticesBySpace.put(space.id(), Collections.unmodifiableSet(members));
            }
        }
        List<NavLocation> keptLocations = new ArrayList<>();
        for (NavLocation location : data.locations()) {
            if (kept.contains(location.vertexId())) {
                keptLocations.add(location);
            }
        }

        RemovalReport removal = new RemovalReport(
                new RemovalReport.Count(allVertices.size(), keptVertices.size()),
                new RemovalReport.Count(allConnections.size(), keptConnections.size()),
                new RemovalReport.Count(data.spaces().size(), keptSpaces.size()),
                new RemovalReport.Count(data.locations().size(), keptLocations.size()));

        return new NavigationGraph(original, reference, Collections.unmodifiableList(issues),
                Collections.unmodifiableList(infos), Collections.unmodifiableList(unreachable), removal,
                keptConnections, keptSpaces, keptVertices, keptVerticesBySpace,
                keptLocations);
    }

    /** Two lengths of the same segment are the same when they differ by less than this (metres). */
    static final double LENGTH_TOLERANCE_M = 1e-6;

    /**
     * Rows of the same segment (same two vertices, in any direction) become one connection that keeps all its
     * spaces (AC1). The rows of one segment must have the same length (within {@link #LENGTH_TOLERANCE_M}); if
     * they do not, the teacher's answer in the forum is that the rows are inconsistent: all the rows of that
     * segment are left out of the graph and each one is reported as an invalid record.
     */
    private static List<NavEdge> mergeSegments(List<EdgeRecord> rows, List<DataIssue> issues) {
        Map<Long, List<EdgeRecord>> bySegment = new LinkedHashMap<>();
        for (EdgeRecord row : rows) {
            int a = Math.min(row.source(), row.target());
            int b = Math.max(row.source(), row.target());
            long key = ((long) a << 32) | (b & 0xFFFFFFFFL);
            bySegment.computeIfAbsent(key, k -> new ArrayList<>()).add(row);
        }

        List<NavEdge> result = new ArrayList<>(bySegment.size());
        for (Map.Entry<Long, List<EdgeRecord>> entry : bySegment.entrySet()) {
            List<EdgeRecord> group = entry.getValue();
            EdgeRecord first = group.get(0);
            int a = (int) (entry.getKey() >> 32);
            int b = entry.getKey().intValue();

            boolean consistent = true;
            for (EdgeRecord row : group) {
                if (Math.abs(row.distanceM() - first.distanceM()) > LENGTH_TOLERANCE_M) {
                    consistent = false;
                    break;
                }
            }
            if (!consistent) {
                for (EdgeRecord row : group) {
                    issues.add(new DataIssue(NavigationReader.EDGES, row.line(), DataIssue.Type.INVALID_RECORD,
                            "segment " + a + "-" + b + " has rows with different lengths (this one has "
                                    + row.distanceM() + "); every row of the segment was left out"));
                }
                continue;
            }

            Set<String> spaceIds = new LinkedHashSet<>();
            boolean vertical = false;
            boolean otherSpace = false;
            for (EdgeRecord row : group) {
                spaceIds.add(row.spaceId());
                if (!row.otherSpaceId().isEmpty()) {
                    spaceIds.add(row.otherSpaceId());
                    otherSpace = true;
                }
                vertical |= row.vertical();
            }
            // In the datasets other_space_id is filled only in the vertical rows; a segment between two spaces
            // comes as repeated rows with another space_id, so two or more spaces also mean "between spaces".
            boolean betweenSpaces = otherSpace || spaceIds.size() > 1;
            EdgeKind kind = vertical ? EdgeKind.BETWEEN_LEVELS
                    : betweenSpaces ? EdgeKind.BETWEEN_SPACES : EdgeKind.INSIDE_SPACE;
            result.add(new NavEdge(first.edgeId(), a, b, first.distanceM(), kind, new ArrayList<>(spaceIds)));
        }
        return result;
    }

    /**
     * Finds the parts and sorts them: most vertices first; with the same number, most connections first; with
     * the same number again, the one with the smallest vertex id first. Fills the three output lists in the
     * same order.
     */
    private static void sortedParts(Graph<NavVertex, NavEdge> graph, Map<Integer, Integer> partOf,
                                    List<ComponentInfo> infos, List<Set<Integer>> partVertices,
                                    List<NavLocation> locations) {
        record Part(List<NavVertex> vertices, int connections, int smallestId) {
        }

        List<Part> parts = new ArrayList<>();
        for (List<NavVertex> part : Algorithms.connectedComponents(graph)) {
            int degrees = 0;
            int smallest = Integer.MAX_VALUE;
            for (NavVertex vertex : part) {
                degrees += graph.outDegree(vertex);
                smallest = Math.min(smallest, vertex.id());
            }
            parts.add(new Part(part, degrees / 2, smallest));
        }
        parts.sort(Comparator.<Part>comparingInt(p -> -p.vertices().size())
                .thenComparingInt(p -> -p.connections())
                .thenComparingInt(Part::smallestId));

        for (int i = 0; i < parts.size(); i++) {
            Set<Integer> ids = new HashSet<>();
            for (NavVertex vertex : parts.get(i).vertices()) {
                ids.add(vertex.id());
                partOf.put(vertex.id(), i);
            }
            partVertices.add(ids);
        }
        int[] stations = new int[parts.size()];
        for (NavLocation location : locations) {
            if (location.type() == LocationType.ROBOT_STATION) {
                stations[partOf.get(location.vertexId())]++;
            }
        }
        for (int i = 0; i < parts.size(); i++) {
            infos.add(new ComponentInfo(i + 1, parts.get(i).vertices().size(), parts.get(i).connections(),
                    stations[i]));
        }
    }

    // ================================================================== the two graphs and the reports

    /** Everything that was read, in all its separate parts. */
    public Graph<NavVertex, NavEdge> originalGraph() {
        return original;
    }

    /** The largest part only: the map that the other planning features use (AC9). */
    public Graph<NavVertex, NavEdge> referenceGraph() {
        return reference;
    }

    /**
     * Number of connections (segments) of a graph of this class. The graph of the lessons stores one edge in
     * each direction, so its {@code numEdges()} is twice this number.
     */
    public int connections(Graph<NavVertex, NavEdge> graph) {
        return graph.isDirected() ? graph.numEdges() : graph.numEdges() / 2;
    }

    /** Number of connections of the reference graph of one kind (AC2). */
    public int connectionCount(EdgeKind kind) {
        int count = 0;
        for (NavEdge edge : connections) {
            if (edge.kind() == kind) {
                count++;
            }
        }
        return count;
    }

    /** Every connected part of the original graph, largest first, with its vertices and edges (AC6). */
    public List<ComponentInfo> components() {
        return components;
    }

    /** Ids of the spaces that no robot station can reach in the original graph, in the order of the file (AC6). */
    public List<String> unreachableSpaces() {
        return unreachableSpaces;
    }

    /** What was removed when only the largest part was kept (AC8). */
    public RemovalReport removal() {
        return removal;
    }

    /** Invalid records and references found while reading, and the repeated segments with two lengths (AC5). */
    public List<DataIssue> issues() {
        return issues;
    }

    // ================================================================== questions about the reference graph

    /** The spaces of the reference graph, in the order of the file. */
    public Collection<NavSpace> spaces() {
        return spaces.values();
    }

    /** One space of the reference graph. */
    public Optional<NavSpace> space(String id) {
        return Optional.ofNullable(spaces.get(id));
    }

    /** One vertex of the reference graph, or {@code null} when there is none with that id. */
    public NavVertex vertex(int id) {
        return vertices.get(id);
    }

    /** The vertices of a space (see the class comment), ordered by id. Empty for an unknown space. */
    public Set<NavVertex> verticesOf(String spaceId) {
        return verticesBySpace.getOrDefault(spaceId, Set.of());
    }

    /** Entrances, main entrances, robot stations and delivery spots of the reference graph (AC4). */
    public List<NavLocation> locations() {
        return locations;
    }

    /** The entrances of a space: its locations of type entrance or main entrance (AC3). */
    public List<NavLocation> entrancesOf(String spaceId) {
        return locations.stream().filter(l -> l.spaceId().equals(spaceId)
                && (l.type() == LocationType.ENTRANCE || l.type() == LocationType.MAIN_ENTRANCE)).toList();
    }

    /** The main entrance of a store, if it has one (AC4). */
    public Optional<NavLocation> mainEntranceOf(String spaceId) {
        return locations.stream()
                .filter(l -> l.spaceId().equals(spaceId) && l.type() == LocationType.MAIN_ENTRANCE).findFirst();
    }

    /** The robot stations (AC4). */
    public List<NavLocation> robotStations() {
        return locations.stream().filter(l -> l.type() == LocationType.ROBOT_STATION).toList();
    }

    /** The delivery spots (AC4). */
    public List<NavLocation> deliverySpots() {
        return locations.stream().filter(l -> l.type() == LocationType.DELIVERY_SPOT).toList();
    }

    /**
     * The map of one space (AC3), as the teacher answered in the forum: the vertices of the space in
     * {@code vertex_spaces.csv} that are in the reference graph, and the horizontal segments of the space whose
     * two ends are among those vertices (including the ones shared with a neighbour space). Vertical segments
     * (elevators) are never in it. A new graph is returned; the reference graph is not changed. For an unknown
     * space the graph is empty.
     */
    public Graph<NavVertex, NavEdge> internalMapOf(String spaceId) {
        Graph<NavVertex, NavEdge> map = new MapGraph<>(false);
        for (NavVertex vertex : verticesOf(spaceId)) {
            map.addVertex(vertex);
        }
        for (NavEdge edge : horizontalEdgesBySpace.getOrDefault(spaceId, List.of())) {
            NavVertex a = vertices.get(edge.vertexA());
            NavVertex b = vertices.get(edge.vertexB());
            if (map.validVertex(a) && map.validVertex(b)) {
                map.addEdge(a, b, edge);
            }
        }
        return map;
    }

    /**
     * The spaces joined to a space (AC2): the ones that share a vertex with it, and the ones joined to it by a
     * segment between spaces or between levels.
     */
    public Set<String> linkedSpaces(String spaceId) {
        Set<String> linked = new TreeSet<>(spacesLinkedByEdges.getOrDefault(spaceId, Set.of()));
        for (NavVertex vertex : verticesOf(spaceId)) {
            linked.addAll(spacesByVertex.getOrDefault(vertex.id(), Set.of()));
        }
        linked.remove(spaceId);
        return linked;
    }

    /**
     * Checks that the reference graph has no broken link (AC7): every segment joins two vertices of the graph
     * and lists only spaces of the graph, and every location and every vertex of a space point to things that
     * are still there.
     *
     * @return a message for each broken link; empty when everything is consistent
     */
    public List<String> brokenLinks() {
        List<String> broken = new ArrayList<>();
        for (Edge<NavVertex, NavEdge> edge : reference.edges()) {
            NavEdge weight = edge.getWeight();
            if (!reference.validVertex(edge.getVOrig()) || !reference.validVertex(edge.getVDest())) {
                broken.add("segment " + weight + " has an end outside the graph");
            }
            for (String space : weight.spaceIds()) {
                if (!spaces.containsKey(space)) {
                    broken.add("segment " + weight + " lists the removed space " + space);
                }
            }
        }
        for (NavLocation location : locations) {
            if (vertices.get(location.vertexId()) == null) {
                broken.add("location " + location.id() + " is on the removed vertex " + location.vertexId());
            }
            if (!spaces.containsKey(location.spaceId())) {
                broken.add("location " + location.id() + " is in the removed space " + location.spaceId());
            }
        }
        verticesBySpace.forEach((space, members) -> {
            if (!spaces.containsKey(space)) {
                broken.add("vertices are listed for the removed space " + space);
            }
            for (NavVertex vertex : members) {
                if (!reference.validVertex(vertex)) {
                    broken.add("space " + space + " lists the removed vertex " + vertex.id());
                }
            }
        });
        if (reference.numVertices() != vertices.size()) {
            broken.add("the graph has " + reference.numVertices() + " vertices but " + vertices.size() + " are known");
        }
        return broken;
    }
}
