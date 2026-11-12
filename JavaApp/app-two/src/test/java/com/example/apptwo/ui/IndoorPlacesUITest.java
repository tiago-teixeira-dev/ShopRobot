package com.example.apptwo.ui;

import com.example.indoor.IndoorMapReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the back-office option that loads the map places and searches them by id
 * ({@link IndoorPlacesUI}, USEI06).
 */
class IndoorPlacesUITest {

    /** The NorteShopping map, seen from the app-two module folder. */
    private static final String REAL_MAP = "../data/export-norteshopping.geojson";

    @TempDir
    Path tempDir;

    private IndoorPlacesUI ui;

    /** Runs the option with the given typed lines and returns what was printed. */
    private String run(String typed) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        ui = new IndoorPlacesUI(new Scanner(new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8))),
                new PrintStream(buffer, true, StandardCharsets.UTF_8), new IndoorMapReader());
        ui.run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("AC1/AC4 - the real map is loaded into a balanced tree of 296 places")
    void loadsTheRealMap() {
        String output = run(REAL_MAP + "\n\n");

        assertTrue(output.contains("Loaded 296 place(s) (rooms and areas) into a balanced BST of height 9."), output);
        assertEquals(296, ui.places().orElseThrow().size());
    }

    @Test
    @DisplayName("AC2/AC5 - searching an id shows every piece of data of the place")
    void showsTheDataOfAPlace() {
        String output = run(REAL_MAP + "\nway/1368168053\n\n");

        assertTrue(output.contains("Place way/1368168053"), output);
        assertTrue(output.contains("Indoor:     room"));
        assertTrue(output.contains("Name:       Worten"));
        assertTrue(output.contains("Levels:     0 (main level 0)"));
        assertTrue(output.contains("Amenity:    -"));
        assertTrue(output.contains("Shop:       electronics"));
        assertTrue(output.contains("addr:unit = Loja 112"));
    }

    @Test
    @DisplayName("AC3 - a place with several levels shows all of them and its main level")
    void showsTheLevelsOfAnElevator() {
        String output = run(REAL_MAP + "\nway/1368406560\n\n");

        assertTrue(output.contains("Levels:     -2, -1, 0, 0.5, 1, 1.5, 2 (main level -2)"), output);
        assertTrue(output.contains(", -10 m]"), output);
    }

    @Test
    @DisplayName("AC5 - an id that does not exist gives a clear not-found message")
    void unknownIdIsNotFound() {
        String output = run(REAL_MAP + "\nway/999\n\n");

        assertTrue(output.contains("Place not found: way/999"), output);
    }

    @Test
    @DisplayName("several ids can be searched before going back")
    void searchesSeveralIds() {
        String output = run(REAL_MAP + "\nway/1368168053\nrelation/18846583\n\n");

        assertTrue(output.contains("Name:       Worten"));
        assertTrue(output.contains("Amenity:    toilets"));
    }

    @Test
    @DisplayName("a missing file gives an error and no tree")
    void missingFileGivesAnError() {
        String output = run(tempDir.resolve("missing.geojson") + "\n");

        assertTrue(output.contains("Error: File not found"), output);
        assertTrue(ui.places().isEmpty());
    }

    @Test
    @DisplayName("the problems of the file are listed")
    void listsTheProblems() throws IOException {
        Path file = tempDir.resolve("map.geojson");
        Files.writeString(file, "{\"type\":\"FeatureCollection\",\"features\":["
                + "{\"type\":\"Feature\",\"id\":\"way/1\",\"properties\":{\"indoor\":\"room\",\"level\":\"abc\"},"
                + "\"geometry\":{\"type\":\"Polygon\",\"coordinates\":[[[0,0],[1,0],[1,1],[0,0]]]}}]}");

        String output = run(file + "\n\n");

        assertTrue(output.contains("Loaded 0 place(s)"), output);
        assertTrue(output.contains("1 problem(s) found:"), output);
        assertTrue(output.contains("way/1"), output);
    }
}
