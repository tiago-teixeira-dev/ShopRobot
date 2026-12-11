package com.example.appthree.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** USEI16 (#400): option 6 of the Planning menu. Maven runs these tests inside {@code JavaApp/app-three}. */
class PlanningCleaningRouteOptionTest {

    private static final Path DATA = Path.of("..", "data", "esinf");

    @TempDir
    Path folder;

    @AfterEach
    void clearFlags() {
        System.clearProperty(PlanningConsoleUI.NIGHT_CLEANING_FLAG);
        System.clearProperty(PlanningConsoleUI.REDUCED_GRAPH_FLAG);
    }

    /** Runs the menu with the given input and returns what was printed. */
    private String run(String input, Path csv) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new PlanningConsoleUI(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8), DATA, folder.resolve("plan.csv"), csv).start();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("TC-07 Given no graph loaded, when option 6 is chosen, then 'Load the navigation graph first.'")
    void givenNoGraphLoaded_whenOption6_thenAskToLoadFirst() {
        String output = run("6\n0\n", folder.resolve("route.csv"));

        assertTrue(output.contains("6. Night cleaning route of a space"), output);
        assertTrue(output.contains("Load the navigation graph first."), output);
    }

    @Test
    @DisplayName("TC-06 Given the feature flag off, when option 6 is chosen, then 'This feature is not available yet.'")
    void givenFlagOff_whenOption6_thenNotAvailable() {
        System.setProperty(PlanningConsoleUI.NIGHT_CLEANING_FLAG, "false");
        Path csv = folder.resolve("route.csv");

        String output = run("6\n0\n", csv);

        assertTrue(output.contains(PlanningConsoleUI.NOT_AVAILABLE), output);
        assertFalse(Files.exists(csv));
    }

    @Test
    @DisplayName("TC-01 TC-05 Given the Small dataset, when space 4 and station 1 are chosen, then the route is shown and saved")
    void givenSmallDataset_whenSpaceAndStationChosen_thenRouteIsShownAndSaved() {
        System.setProperty(PlanningConsoleUI.REDUCED_GRAPH_FLAG, "false");
        Path csv = folder.resolve("route.csv");

        String output = run("1\n1\n6\n4\n1\ny\n0\n", csv);

        assertTrue(output.contains("Night cleaning route of space S0004 Galleria"), output);
        assertTrue(output.contains("from station STATION_L-4"), output);
        assertTrue(output.contains("Total:"), output);
        assertTrue(output.contains("Back to the station:"), output);
        assertTrue(Files.exists(csv));
    }
}
