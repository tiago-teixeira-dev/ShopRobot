package com.example.navigation;

import com.example.graph.Edge;
import com.example.graph.Graph;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** USEI11, AC1 to AC4 and AC6 to AC8, on the small mall of {@link NavFixture}. */
class NavigationGraphTest {

    private static NavVertex v(int id) {
        return NavVertex.of(id, 0);
    }

    private static NavEdge segment(Graph<NavVertex, NavEdge> g, int a, int b) {
        Edge<NavVertex, NavEdge> e = g.edge(v(a), v(b));
        return e == null ? null : e.getWeight();
    }

    // ---------------------------------------------------------------- AC1

    @Test
    @DisplayName("AC1 Given the five files, when loaded, then every connection and its length is kept")
    void givenFiveValidFiles_whenLoaded_thenEveryConnectionAndLengthIsKept() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();
        Graph<NavVertex, NavEdge> original = nav.originalGraph();

        assertEquals(9, original.numVertices());
        assertEquals(6, nav.connections(original), "7 rows, one of them repeated: 6 connections");
        assertEquals(2.0, segment(original, 1, 2).distanceM());
        assertEquals(3.0, segment(original, 2, 3).distanceM());
        assertEquals(1.5, segment(original, 3, 4).distanceM());
        assertEquals(5.0, segment(original, 5, 6).distanceM());
        assertEquals(1.0, segment(original, 7, 8).distanceM());
        assertNull(segment(original, 1, 3), "there is no such segment");
    }

    @Test
    @DisplayName("AC1 Given repeated rows of one segment, when loaded, then it is one connection that keeps all its spaces")
    void givenRepeatedRecordsOfASegment_whenLoaded_thenOneConnectionKeepsAllSpaces() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        NavEdge shared = segment(nav.originalGraph(), 2, 3);

        assertEquals(List.of("S1", "S2"), shared.spaceIds());
        assertEquals(2, shared.edgeId(), "the id of its first row");
        assertEquals(shared, segment(nav.originalGraph(), 3, 2), "the same connection from the other end");
    }

    @Test
    @DisplayName("AC1 Given a segment written in both directions, when loaded, then it is one connection")
    void givenSameSegmentInOppositeDirection_whenLoaded_thenOneConnection() throws Exception {
        NavFixture f = NavFixture.empty();
        f.spaces.add("S1,r/1,,corridor,0.0,1.0,1");
        f.vertices.addAll(List.of("1,0,0,0,0,0,0.0", "2,0,0,0,0,0,0.0"));
        f.edges.addAll(List.of("1,1,2,2.5,S1,,horizontal", "2,2,1,2.5,S1,,horizontal"));

        NavigationGraph nav = f.graph();

        assertEquals(1, nav.connections(nav.originalGraph()));
        assertEquals(List.of("S1"), segment(nav.originalGraph(), 1, 2).spaceIds());
        assertTrue(nav.issues().isEmpty());
    }

    @Test
    @DisplayName("AC1 Given a repeated segment with two lengths, when loaded, then every row of it is left out and reported (forum)")
    void givenRepeatedSegmentWithDifferentLengths_whenLoaded_thenEveryRowIsLeftOutAndReported() throws Exception {
        NavFixture f = NavFixture.empty();
        f.spaces.add("S1,r/1,,corridor,0.0,1.0,1");
        f.vertices.addAll(List.of("1,0,0,0,0,0,0.0", "2,0,0,0,0,0,0.0"));
        f.edges.addAll(List.of("1,1,2,4.0,S1,,horizontal", "2,2,1,3.0,S1,,horizontal"));

        NavigationGraph nav = f.graph();

        assertNull(segment(nav.originalGraph(), 1, 2), "neither the shortest nor the first is chosen");
        assertEquals(2, nav.originalGraph().numVertices(), "the vertices stay");
        assertEquals(0, nav.connections(nav.originalGraph()));
        assertEquals(2, nav.issues().size(), "one report per row");
        assertEquals(List.of(2, 3), nav.issues().stream().map(DataIssue::line).toList());
        assertTrue(nav.issues().stream().allMatch(i -> i.file().equals("edges.csv")
                && i.type() == DataIssue.Type.INVALID_RECORD));
    }

    @Test
    @DisplayName("AC1 Given a repeated segment whose lengths differ by less than the tolerance, when loaded, then it is one connection")
    void givenRepeatedSegmentWithEqualLengthsWithinTolerance_whenLoaded_thenOneConnection() throws Exception {
        NavFixture f = NavFixture.empty();
        f.spaces.add("S1,r/1,,corridor,0.0,1.0,1");
        f.vertices.addAll(List.of("1,0,0,0,0,0,0.0", "2,0,0,0,0,0,0.0"));
        f.edges.addAll(List.of("1,1,2,3.0000000001,S1,,horizontal", "2,2,1,3.0,S1,,horizontal"));

        NavigationGraph nav = f.graph();

        assertEquals(1, nav.connections(nav.originalGraph()));
        assertTrue(nav.issues().isEmpty());
    }

    @Test
    @DisplayName("AC8 Given a segment left out for its lengths, when reported, then it is not counted as removed")
    void givenInconsistentSegment_whenReported_thenItIsNotCountedAsRemoved() throws Exception {
        NavFixture f = NavFixture.mall();
        f.edges.add("8,7,8,9.0,S5,,horizontal"); // 7-8 now has two lengths: 1.0 and 9.0

        NavigationGraph nav = f.graph();

        assertEquals(5, nav.removal().edges().original(), "the segment is not in the graph, so it is not removed from it");
        assertEquals(5, nav.removal().edges().kept());
        assertEquals(2, nav.issues().size());
    }

    // ---------------------------------------------------------------- AC2

    @Test
    @DisplayName("AC2 Given the graph, when its connections are counted, then it has paths inside spaces, between spaces and between levels")
    void givenGraph_whenConnectionsAreCounted_thenInsideSpacesBetweenSpacesAndBetweenLevelsExist() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        assertEquals(2, nav.connectionCount(EdgeKind.INSIDE_SPACE)); // 1-2 and 4-5
        assertEquals(2, nav.connectionCount(EdgeKind.BETWEEN_SPACES)); // 3-4 (other_space_id) and 2-3 (rows of S1 and S2)
        assertEquals(1, nav.connectionCount(EdgeKind.BETWEEN_LEVELS));
        assertEquals(EdgeKind.BETWEEN_LEVELS, segment(nav.referenceGraph(), 5, 6).kind());
        assertEquals(EdgeKind.BETWEEN_SPACES, segment(nav.referenceGraph(), 3, 4).kind());
        assertEquals(1.0, nav.vertex(6).level(), "the vertex keeps its level");
    }

    @Test
    @DisplayName("AC2 Given a segment written as two rows of different spaces and no other_space_id, when loaded, then it is between spaces")
    void givenSegmentOfTwoSpacesWithoutOtherSpaceId_whenLoaded_thenItIsBetweenSpaces() throws Exception {
        NavFixture f = NavFixture.mall();
        f.edges.add("8,2,1,2.0,S2,,horizontal"); // segment 1-2 again, now listed by S2 too (as in the real datasets)

        NavigationGraph nav = f.graph();

        assertEquals(EdgeKind.BETWEEN_SPACES, segment(nav.referenceGraph(), 1, 2).kind());
        assertEquals(Set.of("S1", "S2"), Set.copyOf(segment(nav.referenceGraph(), 1, 2).spaceIds()));
        assertEquals(1, nav.connectionCount(EdgeKind.INSIDE_SPACE));
        assertEquals(3, nav.connectionCount(EdgeKind.BETWEEN_SPACES));
        assertEquals(1, nav.connectionCount(EdgeKind.BETWEEN_LEVELS));
    }

    // ---------------------------------------------------------------- AC3

    @Test
    @DisplayName("AC3 Given a space, when asked, then its entrances and its own internal map are found")
    void givenSpace_whenAsked_thenEntrancesAndInternalMapAreFound() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        assertEquals(Set.of("ENT_S2_4", "MAIN_S2"),
                Set.copyOf(nav.entrancesOf("S2").stream().map(NavLocation::id).toList()));
        assertEquals(1, nav.entrancesOf("S1").size());

        Graph<NavVertex, NavEdge> s1 = nav.internalMapOf("S1");
        assertEquals(Set.of(v(1), v(2), v(3)), Set.copyOf(s1.vertices()));
        assertEquals(2, nav.connections(s1), "1-2 and 2-3; 3-4 has an end outside the vertices of S1");

        Graph<NavVertex, NavEdge> s2 = nav.internalMapOf("S2");
        assertEquals(Set.of(v(2), v(3), v(4), v(5)), Set.copyOf(s2.vertices()));
        assertEquals(3, nav.connections(s2), "2-3 and 3-4 are shared with S1, 4-5 is only of S2");
    }

    @Test
    @DisplayName("AC3 Given a space with an elevator, when its internal map is asked, then the vertical segments are not in it (forum)")
    void givenSpaceWithElevator_whenInternalMapAsked_thenVerticalSegmentsAreNotInIt() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        Graph<NavVertex, NavEdge> s3 = nav.internalMapOf("S3");

        assertEquals(Set.of(v(5)), Set.copyOf(s3.vertices()));
        assertEquals(0, nav.connections(s3), "5-6 is vertical");
        assertEquals(1, nav.connectionCount(EdgeKind.BETWEEN_LEVELS), "but it is still in the reference graph");
    }

    @Test
    @DisplayName("AC3 Given an unknown space, when asked, then there are no entrances and the map is empty")
    void givenUnknownSpace_whenAsked_thenNothingIsFound() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        assertTrue(nav.entrancesOf("S99").isEmpty());
        assertEquals(0, nav.internalMapOf("S99").numVertices());
        assertTrue(nav.space("S99").isEmpty());
        assertEquals("Shoes, and more", nav.space("S2").orElseThrow().name());
    }

    @Test
    @DisplayName("AC3 Given spaces that share a vertex or a segment between spaces, when asked, then they are linked")
    void givenTwoSpaces_whenTheyShareAVertex_thenTheyAreLinked() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        assertEquals(Set.of("S2"), nav.linkedSpaces("S1"));
        assertEquals(Set.of("S1", "S3"), nav.linkedSpaces("S2"));
        assertEquals(Set.of("S2", "S4"), nav.linkedSpaces("S3"), "S3 and S4 are joined by the elevator segment");
    }

    // ---------------------------------------------------------------- AC4

    @Test
    @DisplayName("AC4 Given the graph, when looking for stations, delivery spots and main entrances, then they are identified")
    void givenGraph_whenLookingForLocations_thenStationsDeliverySpotsAndMainEntranceAreFound() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        assertEquals(List.of("STATION_A"), nav.robotStations().stream().map(NavLocation::id).toList());
        assertEquals(List.of("DELIVERY_A"), nav.deliverySpots().stream().map(NavLocation::id).toList());
        NavLocation main = nav.mainEntranceOf("S2").orElseThrow();
        assertEquals("MAIN_S2", main.id());
        assertEquals(4, main.vertexId());
        assertNotNull(nav.vertex(main.vertexId()), "the vertex of the location is in the graph");
        assertTrue(nav.mainEntranceOf("S1").isEmpty(), "S1 has no main entrance");
    }

    // ---------------------------------------------------------------- AC6

    @Test
    @DisplayName("AC6 Given several parts, when built, then every part is listed with its vertices and edges")
    void givenSeveralParts_whenBuilt_thenEachPartHasItsVerticesAndEdges() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        assertEquals(List.of(new ComponentInfo(1, 6, 5, 1), new ComponentInfo(2, 2, 1, 1),
                new ComponentInfo(3, 1, 0, 0)), nav.components());
    }

    @Test
    @DisplayName("AC6 Given a space no robot station can reach, when built, then it is reported")
    void givenSpaceWithoutReachableStation_whenBuilt_thenItIsReported() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();

        assertEquals(List.of("S6"), nav.unreachableSpaces(), "S5 has a station in its part; S6 is alone");
    }

    @Test
    @DisplayName("AC6 Given a graph with no robot station, when built, then every space is unreachable")
    void givenNoStation_whenBuilt_thenEverySpaceIsUnreachable() throws Exception {
        NavFixture f = NavFixture.mall();
        f.locations.removeIf(l -> l.contains("robot_station"));

        assertEquals(List.of("S1", "S2", "S3", "S4", "S5", "S6"), f.graph().unreachableSpaces());
    }

    @Test
    @DisplayName("AC6 Given a space with no vertex at all, when built, then it is unreachable")
    void givenSpaceWithoutVertices_whenBuilt_thenItIsUnreachable() throws Exception {
        NavFixture f = NavFixture.mall();
        f.spaces.add("S7,r/7,Empty,room,0.0,1.0,1");

        NavigationGraph nav = f.graph();

        assertEquals(List.of("S6", "S7"), nav.unreachableSpaces());
        assertFalse(nav.space("S7").isPresent(), "and it is not in the reference graph");
    }

    // ---------------------------------------------------------------- AC7

    @Test
    @DisplayName("AC7 Given several parts, when built, then only the part with the most vertices is kept")
    void givenSeveralParts_whenBuilt_thenOnlyTheLargestIsKept() throws Exception {
        NavigationGraph nav = NavFixture.mall().graph();
        Graph<NavVertex, NavEdge> reference = nav.referenceGraph();

        assertEquals(Set.of(v(1), v(2), v(3), v(4), v(5), v(6)), Set.copyOf(reference.vertices()));
        assertEquals(5, nav.connections(reference));
        assertEquals(9, nav.originalGraph().numVertices(), "the original graph is not changed");
        assertEquals(Set.of("S1", "S2", "S3", "S4"), Set.copyOf(nav.spaces().stream().map(NavSpace::id).toList()));
        assertEquals(5, nav.locations().size());
        assertNull(nav.vertex(7));
        assertTrue(nav.verticesOf("S5").isEmpty());
    }

    @Test
    @DisplayName("AC7 Given the largest part kept, when checked, then no link is broken")
    void givenLargestPartKept_whenChecked_thenNoBrokenLink() throws Exception {
        assertEquals(List.of(), NavFixture.mall().graph().brokenLinks());
    }

    @Test
    @DisplayName("AC7 Given a space that touches two parts, when built, then it is kept with only the vertices of the largest part")
    void givenSpaceInTwoParts_whenBuilt_thenKeptWithTheVerticesOfTheLargest() throws Exception {
        NavFixture f = NavFixture.mall();
        f.vertexSpaces.add("7,S1");

        NavigationGraph nav = f.graph();

        assertEquals(Set.of(v(1), v(2), v(3)), nav.verticesOf("S1"));
        assertEquals(List.of(), nav.brokenLinks());
    }

    @Test
    @DisplayName("AC7 Given two parts with as many vertices, when built, then the one with more connections is kept")
    void givenTwoPartsOfTheSameSize_whenBuilt_thenTheOneWithMoreEdgesIsKept() throws Exception {
        NavFixture f = NavFixture.empty();
        f.spaces.addAll(List.of("S1,r/1,,corridor,0.0,1.0,1", "S2,r/2,,corridor,0.0,1.0,1"));
        f.vertices.addAll(List.of("1,0,0,0,0,0,0.0", "2,0,0,0,0,0,0.0", "3,0,0,0,0,0,0.0",
                "4,0,0,0,0,0,0.0", "5,0,0,0,0,0,0.0", "6,0,0,0,0,0,0.0"));
        f.edges.addAll(List.of("1,1,2,1.0,S1,,horizontal", "2,2,3,1.0,S1,,horizontal",
                "3,4,5,1.0,S2,,horizontal", "4,5,6,1.0,S2,,horizontal", "5,4,6,1.0,S2,,horizontal"));
        f.vertexSpaces.addAll(List.of("1,S1", "2,S1", "3,S1", "4,S2", "5,S2", "6,S2"));

        NavigationGraph nav = f.graph();

        assertEquals(List.of(new ComponentInfo(1, 3, 3, 0), new ComponentInfo(2, 3, 2, 0)), nav.components());
        assertEquals(Set.of(v(4), v(5), v(6)), Set.copyOf(nav.referenceGraph().vertices()));
    }

    @Test
    @DisplayName("AC7 Given a graph in one part, when built, then nothing is removed")
    void givenOnePart_whenBuilt_thenNothingIsRemoved() throws Exception {
        NavFixture f = NavFixture.empty();
        f.spaces.add("S1,r/1,,corridor,0.0,1.0,1");
        f.vertices.addAll(List.of("1,0,0,0,0,0,0.0", "2,0,0,0,0,0,0.0"));
        f.edges.add("1,1,2,1.0,S1,,horizontal");
        f.vertexSpaces.addAll(List.of("1,S1", "2,S1"));
        f.locations.add("STATION,robot_station,1,S1");

        NavigationGraph nav = f.graph();

        assertEquals(1, nav.components().size());
        assertEquals(2, nav.referenceGraph().numVertices());
        assertEquals(List.of(), nav.unreachableSpaces());
    }

    @Test
    @DisplayName("AC7 Given an empty graph, when built, then there are no parts and nothing fails")
    void givenEmptyFiles_whenBuilt_thenNoPartsAndNoFailure() throws Exception {
        NavigationGraph nav = NavFixture.empty().graph();

        assertEquals(0, nav.originalGraph().numVertices());
        assertEquals(0, nav.referenceGraph().numVertices());
        assertTrue(nav.components().isEmpty());
        assertEquals(0.0, nav.removal().vertices().percentRemoved());
    }

    // ---------------------------------------------------------------- AC8

    @Test
    @DisplayName("AC8 Given the largest part kept, when reported, then the removed counts and percentages are right")
    void givenLargestPartKept_whenReported_thenCountsAndPercentagesOfRemovedAreRight() throws Exception {
        RemovalReport removal = NavFixture.mall().graph().removal();

        assertEquals(3, removal.vertices().removed());
        assertEquals(100.0 / 3, removal.vertices().percentRemoved(), 1e-9);
        assertEquals(9, removal.vertices().original());
        assertEquals(1, removal.edges().removed());
        assertEquals(100.0 / 6, removal.edges().percentRemoved(), 1e-9);
        assertEquals(2, removal.spaces().removed());
        assertEquals(100.0 / 3, removal.spaces().percentRemoved(), 1e-9);
        assertEquals(1, removal.locations().removed());
    }

    @Test
    @DisplayName("AC8 Given nothing removed, when reported, then the percentage is zero")
    void givenNoRemoval_whenReported_thenZeroPercent() {
        RemovalReport.Count none = new RemovalReport.Count(10, 10);
        RemovalReport.Count empty = new RemovalReport.Count(0, 0);

        assertEquals(0, none.removed());
        assertEquals(0.0, none.percentRemoved());
        assertEquals(0.0, empty.percentRemoved(), "no division by zero");
    }

    // ---------------------------------------------------------------- reader issues travel with the graph

    @Test
    @DisplayName("AC5 Given invalid rows, when the graph is built, then the problems are available with the graph")
    void givenInvalidRows_whenGraphIsBuilt_thenProblemsAreKept() throws Exception {
        NavFixture f = NavFixture.mall();
        f.edges.add("30,1,99,1.0,S1,,horizontal");

        NavigationGraph nav = f.graph();

        assertEquals(1, nav.issues().size());
        assertEquals(DataIssue.Type.INVALID_REFERENCE, nav.issues().get(0).type());
        assertEquals(6, nav.connections(nav.originalGraph()), "the good rows are still loaded");
    }
}
