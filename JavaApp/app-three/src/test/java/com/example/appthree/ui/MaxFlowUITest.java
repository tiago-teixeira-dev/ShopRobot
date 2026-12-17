package com.example.appthree.ui;

import com.example.navigation.NavigationGraph;
import com.example.navigation.NavigationReader;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * USEI15 (#391): option 5 of the Planning menu, on a small mall written as the five files.
 *
 * <pre>
 * S1 (15) - S2 (5) - S3 (2) - S4 (2)      S1-S2 and S3-S4 by a segment, S2-S3 by a shared vertex
 * </pre>
 * <p>From S1 to S4: maximum flow 2, every space carries 2, the bottleneck is S3 (the first full space).
 * With S2 at capacity 0 there is no path (A4).</p>
 */
class MaxFlowUITest {

    private static final Path DATA = Path.of("..", "data", "esinf");

    @AfterEach
    void clearFlag() {
        System.clearProperty(PlanningConsoleUI.MAX_FLOW_FLAG);
    }

    /** Builds the small mall of the class comment with the reader of USEI11. Complexity: O(1). */
    private static NavigationGraph mall(int capacityOfS2) throws Exception {
        List<String> spaces = new ArrayList<>(List.of("space_id,osm_id,name,type,level,area_m2,capacity_robots_per_min",
                "S1,relation/1,Main street,corridor,0.0,100.0,15", "S2,relation/2,Shop,store,0.0,50.0," + capacityOfS2,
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

    /** Runs the option with the given answers and returns what was printed. */
    private String run(NavigationGraph nav, String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new MaxFlowUI(new BufferedReader(new StringReader(input)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8)).run(nav);
        return bytes.toString(StandardCharsets.UTF_8);
    }

    /** Runs the Planning menu with the given input and returns what was printed. */
    private String runMenu(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new PlanningConsoleUI(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8), DATA).start();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("TC-01 TC-03 Given two linked spaces, when the flow is computed, then the result is printed")
    void resultIsPrinted() throws Exception {
        String output = run(mall(5), "S1\nS4\n");

        assertTrue(output.contains("Network built: 4 spaces, 3 links"), output);
        assertTrue(output.contains("Maximum flow from S1 to S4: 2.00 robots/min"), output);
        assertTrue(output.contains("Flow per space: S1 2.00, S2 2.00, S3 2.00, S4 2.00"), output);
        assertTrue(output.contains("Bottleneck (minimum cut): S3"), output);
    }

    @Test
    @DisplayName("TC-02 Given an unknown space and the same space twice, when typed, then an error and asked again")
    void invalidInputAsksAgain() throws Exception {
        String output = run(mall(5), "X9\nS1\nS1\nS4\n");

        assertTrue(output.contains("Unknown space: X9."), output);
        assertTrue(output.contains("Origin and destination must be different."), output);
        assertTrue(output.contains("Maximum flow from S1 to S4: 2.00 robots/min"), "asked again, then computed");
    }

    @Test
    @DisplayName("TC-04 A4 Given a space with capacity 0 in the way, when the flow is computed, then no path")
    void noPathShowsFlow0() throws Exception {
        String output = run(mall(0), "S1\nS4\n");

        assertTrue(output.contains("No flow from S1 to S4: maximum flow 0 (no path, or a space on the way has capacity 0)."), output);
        assertFalse(output.contains("Bottleneck"), output);
    }

    @Test
    @DisplayName("D10 Given no graph loaded, when the option runs, then 'Load the spaces first.'")
    void noGraphAsksToLoadFirst() {
        String output = run(null, "");

        assertTrue(output.contains("Load the spaces first."), output);
    }

    @Test
    @DisplayName("Given Enter as the origin, when the option runs, then it goes back without a result")
    void enterGoesBack() throws Exception {
        String output = run(mall(5), "\n");

        assertFalse(output.contains("Maximum flow"), output);
    }

    @Test
    @DisplayName("D9 Given no graph loaded, when option 5 is chosen, then it is in the menu and asks to load first")
    void option5IsInTheMenu() {
        String output = runMenu("5\n0\n");

        assertTrue(output.contains("5. Maximum flow between two spaces"), output);
        assertTrue(output.contains("Load the spaces first."), output);
    }

    @Test
    @DisplayName("TC-05 Given the feature flag off, when option 5 is chosen, then 'This feature is not available yet.'")
    void flagOffShowsMessage() {
        System.setProperty(PlanningConsoleUI.MAX_FLOW_FLAG, "false");

        String output = runMenu("5\n0\n");

        assertTrue(output.contains(PlanningConsoleUI.NOT_AVAILABLE), output);
    }
}