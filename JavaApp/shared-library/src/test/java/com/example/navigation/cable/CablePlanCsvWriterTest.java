package com.example.navigation.cable;

import com.example.graph.Graph;
import com.example.graph.map.MapGraph;
import com.example.navigation.EdgeKind;
import com.example.navigation.NavEdge;
import com.example.navigation.NavVertex;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** USEI14 (#383): the CSV file with the full cable plan (D7). */
class CablePlanCsvWriterTest {

    @TempDir
    Path folder;

    /** Returns a segment between a and b inside the given spaces. Complexity: O(1). */
    private static NavEdge seg(int edgeId, int a, int b, double lengthM, String... spaces) {
        return new NavEdge(edgeId, a, b, lengthM, EdgeKind.INSIDE_SPACE, List.of(spaces));
    }

    /** Builds an undirected lesson graph with the given vertices and segments. Complexity: O(V + E). */
    private static Graph<NavVertex, NavEdge> graph(List<Integer> vertices, List<NavEdge> segments) {
        Graph<NavVertex, NavEdge> g = new MapGraph<>(false);
        for (int id : vertices) {
            g.addVertex(NavVertex.of(id, 0));
        }
        for (NavEdge s : segments) {
            g.addEdge(NavVertex.of(s.vertexA(), 0), NavVertex.of(s.vertexB(), 0), s);
        }
        return g;
    }

    @Test
    @DisplayName("Given the plan of the readme example, when written, then the header and one line per chosen segment, part by part")
    void givenReadmeExample_whenWritten_thenOneLinePerSegment() throws IOException {
        CablePlan plan = CablePlanner.plan(graph(List.of(1, 2, 3, 4, 5, 6, 7), List.of(
                seg(10, 1, 3, 1.0, "S1"), seg(11, 2, 3, 2.0, "S1"), seg(12, 1, 2, 4.0, "S1"),
                seg(13, 2, 4, 5.0, "S1"), seg(14, 3, 4, 8.0, "S1"), seg(15, 5, 6, 3.0, "S2"))));
        Path file = folder.resolve("plan.csv");

        CablePlanCsvWriter.write(plan, file);

        assertEquals(List.of(
                CablePlanCsvWriter.HEADER,
                "1;10;1;3;1.0;S1",
                "1;11;2;3;2.0;S1",
                "1;13;2;4;5.0;S1",
                "2;15;5;6;3.0;S2"), Files.readAllLines(file, StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("Given a segment shared by two spaces, when written, then both space ids are in the last column")
    void givenSegmentOfTwoSpaces_whenWritten_thenSpacesSeparatedByCommas() throws IOException {
        CablePlan plan = CablePlanner.plan(graph(List.of(1, 2), List.of(seg(7, 1, 2, 1.25, "S1", "S2"))));
        Path file = folder.resolve("plan.csv");

        CablePlanCsvWriter.write(plan, file);

        assertEquals("1;7;1;2;1.25;S1,S2", Files.readAllLines(file, StandardCharsets.UTF_8).get(1));
    }

    @Test
    @DisplayName("Given an empty plan, when written, then only the header")
    void givenEmptyPlan_whenWritten_thenOnlyHeader() throws IOException {
        Path file = folder.resolve("plan.csv");

        CablePlanCsvWriter.write(new CablePlan(List.of()), file);

        assertEquals(List.of(CablePlanCsvWriter.HEADER), Files.readAllLines(file, StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("Given a folder that does not exist, when written, then the folder is created")
    void givenMissingFolder_whenWritten_thenFolderIsCreated() throws IOException {
        Path file = folder.resolve("output").resolve("usei14-cable-plan.csv");

        CablePlanCsvWriter.write(new CablePlan(List.of()), file);

        assertEquals(1, Files.readAllLines(file, StandardCharsets.UTF_8).size());
    }
}
