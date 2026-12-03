package com.example.appthree.ui;

import com.example.navigation.NavigationGraph;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** USEI11, option of the Planning application. Maven runs these tests inside {@code JavaApp/app-three}. */
class PlanningConsoleUITest {

    private static final Path DATA = Path.of("..", "data", "esinf");

    private PlanningConsoleUI ui;

    @AfterEach
    void clearFlag() {
        System.clearProperty(PlanningConsoleUI.NAVIGATION_FLAG);
    }

    private String run(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ui = new PlanningConsoleUI(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8), DATA);
        ui.start();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Given the Small dataset, when option 1 is chosen, then the parts, the unreachable spaces and the removed data are shown")
    void givenDataset_whenLoadOptionChosen_thenReportIsShown() {
        String output = run("1\n1\n0\n");

        assertTrue(output.contains("Invalid records and references: 0"), output);
        assertTrue(output.contains("Original graph: 5854 vertices, 14501 edges, 18 connected parts"), output);
        assertTrue(output.contains("Part 1: 5360 vertices, 13453 edges, 8 robot stations"), output);
        assertTrue(output.contains("Spaces no robot station can reach: 15"), output);
        assertTrue(output.contains("Largest part kept (reference graph): 5360 vertices, 13453 edges, 334 spaces"), output);
        assertTrue(output.contains("vertices:  494 of 5854 (8.44%)"), output);
        assertTrue(output.contains("spaces:    19 of 353 (5.38%)"), output);
        assertTrue(output.contains("Goodbye!"), output);
    }

    @Test
    @DisplayName("Given a loaded graph, when another feature asks for it, then it gets the same reference graph")
    void givenLoadedGraph_whenAnotherFeatureAsksForIt_thenItGetsTheSameReferenceGraph() {
        run("1\n2\n0\n");

        NavigationGraph nav = ui.navigationGraph().orElseThrow();
        assertEquals(10179, nav.referenceGraph().numVertices());
        assertSame(nav, ui.navigationGraph().orElseThrow(), "every feature gets the one loaded graph");
    }

    @Test
    @DisplayName("Given nothing loaded, when another feature asks for the graph, then there is none")
    void givenNothingLoaded_whenAnotherFeatureAsks_thenThereIsNone() {
        run("0\n");

        assertTrue(ui.navigationGraph().isEmpty());
    }

    @Test
    @DisplayName("Given a folder that does not exist, when option 1 is chosen, then an error is shown and the menu goes on")
    void givenUnknownFolder_whenLoadOptionChosen_thenErrorIsShown() {
        String output = run("1\nno-such-folder\n0\n");

        assertTrue(output.contains("Error: The folder no-such-folder does not exist."), output);
        assertTrue(output.contains("Goodbye!"), output);
        assertTrue(ui.navigationGraph().isEmpty());
    }

    @Test
    @DisplayName("Given files with many invalid rows, when option 1 is chosen, then every invalid row is shown")
    void givenManyInvalidRows_whenLoadOptionChosen_thenEveryOneIsShown(@TempDir Path folder) throws Exception {
        Files.write(folder.resolve("spaces.csv"), List.of("space_id,osm_id,name,type,level,area_m2,capacity_robots_per_min",
                "S1,r/1,,corridor,0.0,1.0,1"));
        Files.write(folder.resolve("vertices.csv"), List.of("vertex_id,longitude,latitude,x_m,y_m,z_m,level",
                "1,0,0,0,0,0,0.0", "2,0,0,0,0,0,0.0"));
        List<String> edges = new ArrayList<>(List.of("edge_id,source_id,target_id,distance_m,space_id,other_space_id,type",
                "1,1,2,1.0,S1,,horizontal"));
        for (int i = 0; i < 30; i++) {
            edges.add((100 + i) + ",1,99,1.0,S1,,horizontal"); // 30 references to a vertex that does not exist
        }
        Files.write(folder.resolve("edges.csv"), edges);
        Files.write(folder.resolve("vertex_spaces.csv"), List.of("vertex_id,space_id", "1,S1", "2,S1"));
        Files.write(folder.resolve("locations.csv"), List.of("location_id,type,vertex_id,space_id"));

        String output = run("1\n" + folder + "\n0\n");

        assertTrue(output.contains("Invalid records and references: 30"), output);
        assertTrue(output.contains("edges.csv line 2"), output);
        assertTrue(output.contains("edges.csv line 31: invalid reference: vertex 99 does not exist"), output);
        assertTrue(!output.contains("more"), "nothing is cut");
    }

    @Test
    @DisplayName("Given a folder name that is not valid, when option 1 is chosen, then an error is shown and the menu goes on")
    void givenInvalidFolderName_whenLoadOptionChosen_thenErrorIsShown() {
        String output = run("1\n<>|?*\n0\n");

        assertTrue(output.contains("Error:"), output);
        assertTrue(output.contains("Goodbye!"), output);
    }

    @Test
    @DisplayName("Given the feature flag off, when option 1 is chosen, then the option is not available")
    void givenFlagOff_whenMenuOpens_thenOptionNotAvailable() {
        System.setProperty(PlanningConsoleUI.NAVIGATION_FLAG, "false");

        String output = run("1\n0\n");

        assertTrue(output.contains("This feature is not available yet."), output);
        assertTrue(ui.navigationGraph().isEmpty());
    }

    @Test
    @DisplayName("Given an unknown option, when typed, then the menu says so and goes on")
    void givenUnknownOption_whenTyped_thenInvalidOptionMessage() {
        String output = run("7\n0\n");

        assertTrue(output.contains("Invalid option! Please try again."), output);
    }

    @Test
    @DisplayName("Given the input ends without 0, when the menu is open, then it stops")
    void givenInputEnds_whenMenuIsOpen_thenItStops() {
        String output = run("");

        assertTrue(output.contains("Goodbye!"), output);
    }
}
