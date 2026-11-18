package com.example.apptwo.ui;

import com.example.indoor.GeoPoint;
import com.example.indoor.IndoorFeature;
import com.example.indoor.IndoorFeatureTree;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the console screen of the search by name and type {@link IndoorSearchUI} (USEI07).
 *
 * <p>Written first (TDD, #171), before the screen. The places are built by hand, so no map file is read.</p>
 */
class IndoorSearchUITest {

    private static IndoorFeature place(String id, String name, List<Double> levels, String shop) {
        return new IndoorFeature(id, "room", name, levels, null, shop,
                new GeoPoint(-8.656, 41.180), Map.of());
    }

    private static final IndoorFeatureTree PLACES = IndoorFeatureTree.build(List.of(
            place("way/1", "O Boticário", List.of(0.0), "perfumery"),
            place("way/2", "O Quiosque", List.of(1.0), "kiosk"),
            place("way/3", "Worten", List.of(0.0), "electronics"),
            place("way/4", "Zara", List.of(1.0), "clothes")));

    /**
     * Runs the screen with the given input, one answer per line.
     *
     * @param places the tree of USEI06, or null if the map was not loaded
     * @param input  what the user types
     * @return everything the screen printed
     */
    private static String run(IndoorFeatureTree places, String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new IndoorSearchUI(new Scanner(input), new PrintStream(output, true, StandardCharsets.UTF_8), places).run();
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("AC1, AC3 - search by name shows the place of the selected range")
    void searchByNameShowsPlaces() {
        String out = run(PLACES, "way/1\nway/4\n1\nWorten\n0\n");

        assertTrue(out.contains("4 place(s) selected."));
        assertTrue(out.contains("1 place(s) found."));
        assertTrue(out.contains("way/3 | room | Worten"));
    }

    @Test
    @DisplayName("AC3 - search by the start of the name keeps the space of \"O \"")
    void searchByStartOfNameShowsPlaces() {
        String out = run(PLACES, "way/1\nway/4\n2\nO \n0\n");

        assertTrue(out.contains("2 place(s) found."));
        assertTrue(out.contains("O Boticário"));
        assertTrue(out.contains("O Quiosque"));
    }

    @Test
    @DisplayName("AC4 - search by type on one level, in any case")
    void searchByTypeOnOneLevel() {
        String out = run(PLACES, "way/1\nway/4\n3\nCLOTHES\n1\n0\n");

        assertTrue(out.contains("1 place(s) found."));
        assertTrue(out.contains("Zara"));
    }

    @Test
    @DisplayName("a place outside the selected range is not found: \"No places found.\"")
    void emptyResultShowsMessage() {
        String out = run(PLACES, "way/1\nway/3\n1\nZara\n0\n");

        assertTrue(out.contains("3 place(s) selected."));
        assertTrue(out.contains("No places found."));
        assertFalse(out.contains("way/4 | room | Zara"));
    }

    @Test
    @DisplayName("a range with the first id after the second shows a clear message")
    void invalidRangeShowsMessage() {
        String out = run(PLACES, "way/4\nway/1\n");

        assertTrue(out.contains("Invalid range: the first id is after the second."));
    }

    @Test
    @DisplayName("without the map loaded, the screen asks to load it first")
    void mapNotLoadedShowsMessage() {
        String out = run(null, "");

        assertTrue(out.contains("Load the map first (option 8)."));
    }
}