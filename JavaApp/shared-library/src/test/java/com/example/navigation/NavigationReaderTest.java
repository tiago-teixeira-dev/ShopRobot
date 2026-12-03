package com.example.navigation;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** USEI11, AC1 and AC5: reading and validating the five files. */
@Disabled("USEI11 #355: the reader is not written yet")
class NavigationReaderTest {

    private static List<DataIssue> issues(NavFixture f) throws NavigationReadException {
        return f.read().issues();
    }

    private static long count(List<DataIssue> issues, String file, DataIssue.Type type) {
        return issues.stream().filter(i -> i.file().equals(file) && i.type() == type).count();
    }

    @Test
    @DisplayName("Given five valid files, when read, then every row is kept and nothing is reported")
    void givenFiveValidFiles_whenRead_thenEveryRowIsKeptAndNothingIsReported() throws Exception {
        NavigationData data = NavFixture.mall().read();

        assertEquals(6, data.spaces().size());
        assertEquals(9, data.vertices().size());
        assertEquals(7, data.edges().size());
        assertEquals(12, data.vertexSpaces().size());
        assertEquals(6, data.locations().size());
        assertTrue(data.issues().isEmpty(), data.issues().toString());
        assertEquals("Shoes, and more", data.spaces().get(1).name(), "a quoted name keeps its comma");
    }

    @Test
    @DisplayName("Given a vertex with a text instead of a number, when read, then it is an invalid record with its line")
    void givenAVertexWithATextInsteadOfANumber_whenRead_thenInvalidRecordWithItsLine() throws Exception {
        NavFixture f = NavFixture.mall();
        f.vertices.set(3, "3,-8.6,41.1,abc,0.0,0.0,0.0");

        NavigationData data = f.read();

        assertEquals(8, data.vertices().size());
        DataIssue issue = data.issues().stream().filter(i -> i.file().equals("vertices.csv")).findFirst().orElseThrow();
        assertEquals(DataIssue.Type.INVALID_RECORD, issue.type());
        assertEquals(4, issue.line());
    }

    @Test
    @DisplayName("Given rows with a wrong number of columns, when read, then each one is an invalid record")
    void givenRowsWithAWrongNumberOfColumns_whenRead_thenEachOneIsAnInvalidRecord() throws Exception {
        NavFixture f = NavFixture.mall();
        f.spaces.add("S7,relation/7,Short");
        f.vertexSpaces.add("1");
        f.locations.add("X,entrance,1,S1,extra");

        List<DataIssue> issues = issues(f);

        assertEquals(1, count(issues, "spaces.csv", DataIssue.Type.INVALID_RECORD));
        assertEquals(1, count(issues, "vertex_spaces.csv", DataIssue.Type.INVALID_RECORD));
        assertEquals(1, count(issues, "locations.csv", DataIssue.Type.INVALID_RECORD));
    }

    @Test
    @DisplayName("Given repeated ids, when read, then the repeated rows are invalid records and the first one is kept")
    void givenRepeatedIds_whenRead_thenTheRepeatedRowsAreInvalidRecords() throws Exception {
        NavFixture f = NavFixture.mall();
        f.spaces.add("S1,relation/9,Again,store,0.0,1.0,1");
        f.vertices.add("2,-8.6,41.1,0.0,0.0,0.0,0.0");
        f.edges.add("1,8,9,1.0,S5,,horizontal");
        f.locations.add("MAIN_S2,main_entrance,4,S2");

        NavigationData data = f.read();

        assertEquals(1, count(data.issues(), "spaces.csv", DataIssue.Type.INVALID_RECORD));
        assertEquals(1, count(data.issues(), "vertices.csv", DataIssue.Type.INVALID_RECORD));
        assertEquals(1, count(data.issues(), "edges.csv", DataIssue.Type.INVALID_RECORD));
        assertEquals(1, count(data.issues(), "locations.csv", DataIssue.Type.INVALID_RECORD));
        assertEquals(6, data.spaces().size());
        assertEquals("Main street", data.spaces().get(0).name());
    }

    @Test
    @DisplayName("Given a segment with no length, a negative length, a loop or an unknown type, when read, then each is invalid")
    void givenBadEdges_whenRead_thenEachOneIsAnInvalidRecord() throws Exception {
        NavFixture f = NavFixture.mall();
        f.edges.addAll(List.of(
                "10,8,9,0,S5,,horizontal",
                "11,8,9,-2.5,S5,,horizontal",
                "12,8,8,1.0,S5,,horizontal",
                "13,8,9,1.0,S5,,diagonal",
                "14,8,9,,S5,,horizontal"));

        NavigationData data = f.read();

        assertEquals(5, count(data.issues(), "edges.csv", DataIssue.Type.INVALID_RECORD));
        assertEquals(7, data.edges().size());
    }

    @Test
    @DisplayName("Given a segment that points to a missing vertex or space, when read, then each is an invalid reference")
    void givenReferencesToMissingVertexOrSpace_whenRead_thenEachOneIsAnInvalidReference() throws Exception {
        NavFixture f = NavFixture.mall();
        f.edges.addAll(List.of(
                "20,1,99,1.0,S1,,horizontal",
                "21,98,1,1.0,S1,,horizontal",
                "22,1,2,1.0,S99,,horizontal",
                "23,1,2,1.0,S1,S98,horizontal"));
        f.vertexSpaces.addAll(List.of("99,S1", "1,S99"));
        f.locations.addAll(List.of("L1,entrance,99,S1", "L2,entrance,1,S99"));

        NavigationData data = f.read();

        assertEquals(4, count(data.issues(), "edges.csv", DataIssue.Type.INVALID_REFERENCE));
        assertEquals(2, count(data.issues(), "vertex_spaces.csv", DataIssue.Type.INVALID_REFERENCE));
        assertEquals(2, count(data.issues(), "locations.csv", DataIssue.Type.INVALID_REFERENCE));
        assertEquals(7, data.edges().size(), "the segments with a broken reference are left out");
        assertEquals(12, data.vertexSpaces().size());
        assertEquals(6, data.locations().size());
    }

    @Test
    @DisplayName("Given a location with an unknown type, when read, then it is an invalid record")
    void givenALocationWithAnUnknownType_whenRead_thenItIsAnInvalidRecord() throws Exception {
        NavFixture f = NavFixture.mall();
        f.locations.add("L3,parking,1,S1");

        assertEquals(1, count(issues(f), "locations.csv", DataIssue.Type.INVALID_RECORD));
    }

    @Test
    @DisplayName("Given the same vertex and space twice in vertex_spaces, when read, then it is kept once and not reported")
    void givenTheSameVertexAndSpaceTwice_whenRead_thenKeptOnce() throws Exception {
        NavFixture f = NavFixture.mall();
        f.vertexSpaces.add("1,S1");

        NavigationData data = f.read();

        assertEquals(12, data.vertexSpaces().size());
        assertTrue(data.issues().isEmpty());
    }

    @Test
    @DisplayName("Given files with only the header, when read, then there is nothing to build and nothing is reported")
    void givenOnlyHeaders_whenRead_thenNothingIsReported() throws Exception {
        NavigationData data = NavFixture.empty().read();

        assertTrue(data.vertices().isEmpty());
        assertTrue(data.edges().isEmpty());
        assertTrue(data.issues().isEmpty());
    }

    @Test
    @DisplayName("Given blank lines and a BOM, when read, then they are ignored")
    void givenBlankLinesAndABom_whenRead_thenTheyAreIgnored() throws Exception {
        NavFixture f = NavFixture.mall();
        f.vertices.set(0, "﻿" + NavFixture.VERTICES_HEADER);
        f.vertices.add("");
        f.vertices.add("   ");

        NavigationData data = f.read();

        assertEquals(9, data.vertices().size());
        assertTrue(data.issues().isEmpty());
    }

    @Test
    @DisplayName("Given a file with no lines at all, when read, then it cannot be read")
    void givenAFileWithNoLines_whenRead_thenReadException() {
        NavFixture f = NavFixture.mall();
        f.edges.clear();

        NavigationReadException e = assertThrows(NavigationReadException.class, f::read);
        assertTrue(e.getMessage().contains("edges.csv"), e.getMessage());
    }

    @Test
    @DisplayName("Given a header without a needed column, when read, then it cannot be read")
    void givenAHeaderWithoutANeededColumn_whenRead_thenReadException() {
        NavFixture f = NavFixture.mall();
        f.edges.set(0, "edge_id,source_id,target_id,space_id,other_space_id,type");

        NavigationReadException e = assertThrows(NavigationReadException.class, f::read);
        assertTrue(e.getMessage().contains("distance_m"), e.getMessage());
    }

    @Test
    @DisplayName("Given a folder, when the five files are read, then they are loaded")
    void givenAFolderWithTheFiveFiles_whenRead_thenTheyAreLoaded(@TempDir Path folder) throws Exception {
        NavFixture f = NavFixture.mall();
        write(folder, "spaces.csv", f.spaces);
        write(folder, "vertices.csv", f.vertices);
        write(folder, "edges.csv", f.edges);
        write(folder, "vertex_spaces.csv", f.vertexSpaces);
        write(folder, "locations.csv", f.locations);

        NavigationData data = NavigationReader.read(folder);

        assertEquals(9, data.vertices().size());
        assertEquals("Shoes, and more", data.spaces().get(1).name());
        assertTrue(data.issues().isEmpty());
    }

    @Test
    @DisplayName("Given a folder without one file, when read, then it cannot be read and the file is named")
    void givenAFolderWithoutOneFile_whenRead_thenReadExceptionNamesTheFile(@TempDir Path folder) throws Exception {
        NavFixture f = NavFixture.mall();
        write(folder, "spaces.csv", f.spaces);
        write(folder, "vertices.csv", f.vertices);
        write(folder, "edges.csv", f.edges);
        write(folder, "vertex_spaces.csv", f.vertexSpaces);

        NavigationReadException e = assertThrows(NavigationReadException.class, () -> NavigationReader.read(folder));
        assertTrue(e.getMessage().contains("locations.csv"), e.getMessage());
    }

    @Test
    @DisplayName("Given a folder that does not exist, when read, then it cannot be read")
    void givenAFolderThatDoesNotExist_whenRead_thenReadException(@TempDir Path folder) {
        assertThrows(NavigationReadException.class, () -> NavigationReader.read(folder.resolve("nothing")));
    }

    private static void write(Path folder, String name, List<String> lines) throws IOException {
        Files.write(folder.resolve(name), lines);
    }
}
