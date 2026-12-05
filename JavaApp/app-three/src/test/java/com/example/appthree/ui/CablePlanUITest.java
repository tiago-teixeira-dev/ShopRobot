package com.example.appthree.ui;

import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * USEI14 (#383): the cable plan option, on a small mall written as the five files.
 *
 * <pre>
 * Part 1 (6 vertices): V1 -2- V2 -3- V3 -1.5- V4 -4- V5 -5- V6
 * Part 2 (2 vertices): V7 -1- V8
 * Part 3 (1 vertex):   V9
 * </pre>
 * <p>Reference graph: 5 segments, 15.50 m. Original graph: 6 segments, 3 parts, 16.50 m.</p>
 */
class CablePlanUITest {

    @TempDir
    Path folder;

    /** Builds the small mall of the class comment with the reader of USEI11. Complexity: O(1). */
    private static NavigationGraph mall() throws Exception {
        List<String> spaces = new ArrayList<>(List.of("space_id,osm_id,name,type,level,area_m2,capacity_robots_per_min",
                "S1,relation/1,Main street,corridor,0.0,100.0,15", "S2,relation/2,Shop,store,0.0,50.0,5",
                "S3,relation/3,,elevator,0.0,4.0,2", "S4,relation/4,,elevator,1.0,4.0,2",
                "S5,relation/5,Far store,store,0.0,30.0,5", "S6,relation/6,Lonely store,store,0.0,20.0,5"));
        List<String> vertices = new ArrayList<>(List.of("vertex_id,longitude,latitude,x_m,y_m,z_m,level"));
        for (int id = 1; id <= 9; id++) {
            vertices.add(id + ",-8.6,41.1," + id + ".0,0.0," + (id == 6 ? "5.0,1.0" : "0.0,0.0"));
        }
        List<String> edges = List.of("edge_id,source_id,target_id,distance_m,space_id,other_space_id,type",
                "1,1,2,2.0,S1,,horizontal", "2,2,3,3.0,S1,,horizontal", "3,3,4,1.5,S1,S2,horizontal",
                "5,4,5,4.0,S2,,horizontal", "6,5,6,5.0,S3,S4,vertical", "7,7,8,1.0,S5,,horizontal");
        List<String> vertexSpaces = List.of("vertex_id,space_id", "1,S1", "2,S1", "3,S1", "3,S2", "4,S2", "5,S2",
                "5,S3", "6,S4", "7,S5", "8,S5", "9,S6");
        List<String> locations = List.of("location_id,type,vertex_id,space_id", "ENT_S1_1,entrance,1,S1",
                "STATION_A,robot_station,1,S1", "STATION_B,robot_station,7,S5");
        return NavigationGraph.from(NavigationReader.read(spaces, vertices, edges, vertexSpaces, locations));
    }

    /** Runs the option with the given answers and returns what was printed. Complexity: O(E log E). */
    private String run(NavigationGraph nav, String input, Path csv) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new CablePlanUI(new BufferedReader(new StringReader(input)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8), csv).run(nav);
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("AC1 AC4 Given the reference graph, when planned, then the summary shows the segments, one part and the length")
    void givenReferenceGraph_whenPlanned_thenSummaryIsPrinted() throws Exception {
        String output = run(mall(), "1\nn\n", folder.resolve("plan.csv"));

        assertTrue(output.contains("Cable plan (reference graph)"), output);
        assertTrue(output.contains("Segments chosen: 5 of 5"), output);
        assertTrue(output.contains("Parts: 1"), output);
        assertTrue(output.contains("Total length: 15.50 m"), output);
        assertTrue(output.contains("Part 1: 6 vertices, 5 segments, 15.50 m"), output);
    }

    @Test
    @DisplayName("AC3 Given the original graph, when planned, then the number of parts and the length of each part")
    void givenOriginalGraph_whenPlanned_thenEveryPartIsShown() throws Exception {
        String output = run(mall(), "2\nn\n", folder.resolve("plan.csv"));

        assertTrue(output.contains("Cable plan (original graph)"), output);
        assertTrue(output.contains("Segments chosen: 6 of 6"), output);
        assertTrue(output.contains("Parts: 3"), output);
        assertTrue(output.contains("Total length: 16.50 m"), output);
        assertTrue(output.contains("Part 2: 2 vertices, 1 segments, 1.00 m"), output);
        assertTrue(output.contains("Part 3: 1 vertices, 0 segments, 0.00 m"), output);
    }

    @Test
    @DisplayName("AC4 Given the answer y, when planned, then every chosen segment is printed")
    void givenAnswerYes_whenPlanned_thenSegmentsArePrinted() throws Exception {
        String output = run(mall(), "1\ny\n", folder.resolve("plan.csv"));

        assertTrue(output.contains("Part 1  E3  V3 - V4  1.50 m  (S1, S2)"), output);
        assertTrue(output.contains("Part 1  E6  V5 - V6  5.00 m  (S3, S4)"), output);
    }

    @Test
    @DisplayName("Given the answer n, when planned, then the segments are not printed")
    void givenAnswerNo_whenPlanned_thenSegmentsAreNotPrinted() throws Exception {
        String output = run(mall(), "1\nn\n", folder.resolve("plan.csv"));

        assertFalse(output.contains("  E3  "), output);
    }

    @Test
    @DisplayName("D7 Given a plan, when planned, then the full plan is saved in the CSV file")
    void givenPlan_whenPlanned_thenCsvIsWritten() throws Exception {
        Path csv = folder.resolve("output").resolve("usei14-cable-plan.csv");

        String output = run(mall(), "2\nn\n", csv);

        assertTrue(output.contains("The full plan was saved in " + csv + "."), output);
        assertEquals(1 + 6, Files.readAllLines(csv, StandardCharsets.UTF_8).size(), "header and 6 segments");
    }

    @Test
    @DisplayName("D10 Given no graph loaded, when the option runs, then 'Load the navigation graph first.'")
    void givenNoGraph_whenRun_thenAskToLoadFirst() {
        Path csv = folder.resolve("plan.csv");

        String output = run(null, "", csv);

        assertTrue(output.contains("Load the navigation graph first."), output);
        assertFalse(Files.exists(csv));
    }

    @Test
    @DisplayName("Given an invalid graph choice, when the option runs, then an error and no plan")
    void givenInvalidGraphChoice_whenRun_thenErrorAndNoPlan() throws Exception {
        Path csv = folder.resolve("plan.csv");

        String output = run(mall(), "9\n", csv);

        assertTrue(output.contains(CablePlanUI.INVALID_GRAPH), output);
        assertFalse(Files.exists(csv));
    }

    @Test
    @DisplayName("Given a file that cannot be written, when planned, then an error and the option goes on")
    void givenFileCannotBeWritten_whenPlanned_thenErrorIsShown() throws Exception {
        Path blocked = folder.resolve("blocked");
        Files.writeString(blocked, "a file, not a folder");

        String output = run(mall(), "1\ny\n", blocked.resolve("plan.csv"));

        assertTrue(output.contains("Error: the plan could not be saved in"), output);
        assertTrue(output.contains("  E3  "), "the segments are still shown");
    }
}
