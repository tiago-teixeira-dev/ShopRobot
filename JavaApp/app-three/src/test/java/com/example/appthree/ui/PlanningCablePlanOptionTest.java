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

/** USEI14 (#383): option 2 of the Planning menu. Maven runs these tests inside {@code JavaApp/app-three}. */
class PlanningCablePlanOptionTest {

    private static final Path DATA = Path.of("..", "data", "esinf");

    @TempDir
    Path folder;

    @AfterEach
    void clearFlag() {
        System.clearProperty(PlanningConsoleUI.CABLE_PLAN_FLAG);
    }

    /** Runs the menu with the given input and returns what was printed. Complexity: O(E log E) per plan. */
    private String run(String input, Path csv) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new PlanningConsoleUI(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8), DATA, csv).start();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("TC-04 Given no graph loaded, when option 2 is chosen, then 'Load the navigation graph first.'")
    void givenNoGraphLoaded_whenOption2_thenAskToLoadFirst() {
        String output = run("2\n0\n", folder.resolve("plan.csv"));

        assertTrue(output.contains("2. Plan the cable infrastructure"), output);
        assertTrue(output.contains("Load the navigation graph first."), output);
    }

    @Test
    @DisplayName("TC-05 Given the feature flag off, when option 2 is chosen, then 'This feature is not available yet.'")
    void givenFlagOff_whenOption2_thenNotAvailable() {
        System.setProperty(PlanningConsoleUI.CABLE_PLAN_FLAG, "false");
        Path csv = folder.resolve("plan.csv");

        String output = run("2\n0\n", csv);

        assertTrue(output.contains(PlanningConsoleUI.NOT_AVAILABLE), output);
        assertFalse(Files.exists(csv));
    }

    @Test
    @DisplayName("TC-01 Given the Small dataset, when the reference graph is planned, then one part with V - 1 segments")
    void givenSmallDataset_whenReferenceGraphPlanned_thenOnePart() {
        String output = run("1\n1\n2\n1\nn\n0\n", folder.resolve("plan.csv"));

        assertTrue(output.contains("Segments chosen: 5359 of 13453"), output);
        assertTrue(output.contains("Parts: 1"), output);
    }

    @Test
    @DisplayName("TC-02 Given the Small dataset, when the original graph is planned, then the parts of USEI11")
    void givenSmallDataset_whenOriginalGraphPlanned_thenPartsOfUsei11() {
        Path csv = folder.resolve("plan.csv");

        String output = run("1\n1\n2\n2\nn\n0\n", csv);

        assertTrue(output.contains("Segments chosen: 5836 of 14501"), output);
        assertTrue(output.contains("Parts: 18"), output);
        assertTrue(output.contains("Part 1: 5360 vertices, 5359 segments"), output);
        assertTrue(Files.exists(csv));
    }
}
