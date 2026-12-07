package com.example.appthree.ui;

import com.example.navigation.NavigationGraph;
import com.example.navigation.reduced.ReducedNavigationGraph;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * USEI12 (#367): option 3 of the Planning menu and the reduced graph built when the network is loaded (AC7, AC8).
 * Maven runs these tests inside {@code JavaApp/app-three}.
 */
class PlanningReducedGraphOptionTest {

    private static final Path DATA = Path.of("..", "data", "esinf");

    private PlanningConsoleUI ui;

    @AfterEach
    void clearFlag() {
        System.clearProperty(PlanningConsoleUI.REDUCED_GRAPH_FLAG);
    }

    /** Runs the menu with the given input and returns what was printed. */
    private String run(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ui = new PlanningConsoleUI(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8), DATA);
        ui.start();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Given no graph loaded, when option 3 is chosen, then 'Load the navigation graph first.'")
    void givenNoGraphLoaded_whenOption3_thenAskToLoadFirst() {
        String output = run("3\n0\n");

        assertTrue(output.contains("3. Reduced graph and distance matrix"), output);
        assertTrue(output.contains("Load the navigation graph first."), output);
    }

    @Test
    @DisplayName("Given the feature flag off, when the graph is loaded and option 3 chosen, then nothing is built")
    void givenFlagOff_whenLoadedAndOption3_thenNotAvailable() {
        System.setProperty(PlanningConsoleUI.REDUCED_GRAPH_FLAG, "false");

        String output = run("1\n1\n3\n0\n");

        assertTrue(output.contains(PlanningConsoleUI.NOT_AVAILABLE), output);
        assertFalse(output.contains("Reduced graph ready"), output);
        assertTrue(ui.reducedGraph().isEmpty());
    }

    @Test
    @DisplayName("AC7 AC8 Given the Small dataset, when loaded and option 3 chosen, then the sizes and the reduction")
    void givenSmallDataset_whenOption3_thenSizesAndReduction() {
        String output = run("1\n1\n3\n\n0\n");

        assertTrue(output.contains("Reduced graph ready"), "built when the network is loaded (AC7)\n" + output);
        assertTrue(output.contains("Detailed graph: 5360 vertices, 13453 edges"), output);
        assertTrue(output.contains("Reduced graph: 2653 vertices, 25019 edges"), output);
        assertTrue(output.contains("Vertex reduction: 50.50%"), output);
    }

    @Test
    @DisplayName("AC7 Given a loaded network, when option 3 is chosen, then the same reduced graph is used; a new load builds another")
    void givenLoadedNetwork_whenOption3_thenKeptInMemoryUntilANewLoad() {
        run("1\n1\n3\n\n0\n");
        ReducedNavigationGraph first = ui.reducedGraph().orElseThrow();
        assertSame(first, ui.reducedGraph().orElseThrow(), "kept while the network does not change");

        PlanningConsoleUI firstUi = ui;
        run("1\n1\n0\n");
        assertNotSame(firstUi.reducedGraph().orElseThrow(), ui.reducedGraph().orElseThrow(),
                "a new load gives a new network, so a new reduced graph");
    }

    @Test
    @DisplayName("AC6 Given two locations, when asked in option 3, then the distance of the matrix in metres")
    void givenTwoLocations_whenAsked_thenDistanceOfTheMatrix() {
        String output = run("1\n1\n3\nSTATION_L-4\nDELIVERY_L-3\n\n0\n");

        NavigationGraph nav = ui.navigationGraph().orElseThrow();
        double expected = ui.reducedGraph().orElseThrow().distance(nav.vertex(5839), nav.vertex(5842));
        assertTrue(output.contains(String.format(Locale.ROOT,
                "Shortest distance from STATION_L-4 to DELIVERY_L-3: %.2f m", expected)), output);
    }

    @Test
    @DisplayName("Given an unknown location, when asked in option 3, then 'Unknown location'")
    void givenUnknownLocation_whenAsked_thenUnknownLocation() {
        String output = run("1\n1\n3\nNOPE\n\n0\n");

        assertTrue(output.contains("Unknown location: NOPE"), output);
    }
}
