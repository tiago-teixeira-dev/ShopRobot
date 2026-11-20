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

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the console screen of the nearest search {@link NearestPlaceUI} (USEI10).
 *
 * <p>Written first (TDD, #193). The places are built by hand, so no map file is read.
 * 0.0001 degrees of longitude is about 8.4 m.</p>
 */
class NearestPlaceUITest {

    private static IndoorFeature place(String id, double eastOfHere, List<Double> levels, String amenity, String shop) {
        return new IndoorFeature(id, "room", id, levels, amenity, shop,
                new GeoPoint(-8.656 + eastOfHere, 41.180), Map.of());
    }

    private static final IndoorFeatureTree PLACES = IndoorFeatureTree.build(List.of(
            place("way/1", 0.00010, List.of(0.0), "cafe", null),
            place("way/3", 0.0, List.of(1.0), "cafe", null),
            place("way/4", 0.00020, List.of(0.0), null, "pharmacy")));

    /** Position of the customer, typed as in the console. */
    private static final String HERE = "-8.656 41.18 0";

    /**
     * Runs the screen with the given input, one answer per line.
     *
     * @param places the tree of USEI06, or null if the map was not loaded
     * @param input  what the user types
     * @return everything the screen printed
     */
    private static String run(IndoorFeatureTree places, String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new NearestPlaceUI(new Scanner(input), new PrintStream(output, true, StandardCharsets.UTF_8), places).run();
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("AC1 - the screen builds the 3D tree with the establishments of the map")
    void loadsTheEstablishments() {
        assertTrue(run(PLACES, "\n").contains("Loaded 3 establishment point(s)"));
    }

    @Test
    @DisplayName("AC3, AC4 - the nearest cafe is the one upstairs, 5 m away")
    void searchShowsTheNearestPlace() {
        String out = run(PLACES, "cafe\n1\n" + HERE + "\n\n");

        assertTrue(out.contains("Nearest: way/3"), out);
        assertTrue(out.contains("altitude 5 m, 5.00 m away"), out);
    }

    @Test
    @DisplayName("AC3 - the category shop does not find a cafe that is an amenity")
    void categoryIsUsed() {
        String out = run(PLACES, "cafe\n2\n" + HERE + "\n\n");

        assertTrue(out.contains("No place of type cafe found."), out);
    }

    @Test
    @DisplayName("AC6 - a type that no place has shows a clear message")
    void unknownTypeShowsMessage() {
        String out = run(PLACES, "spa\n3\n" + HERE + "\n\n");

        assertTrue(out.contains("No place of type spa found."), out);
    }

    @Test
    @DisplayName("several searches before going back")
    void severalSearches() {
        String out = run(PLACES, "cafe\n1\n" + HERE + "\npharmacy\n2\n" + HERE + "\n\n");

        assertTrue(out.contains("Nearest: way/3"), out);
        assertTrue(out.contains("Nearest: way/4"), out);
    }

    @Test
    @DisplayName("an invalid category shows a message and asks again")
    void invalidCategoryShowsMessage() {
        String out = run(PLACES, "cafe\n9\n\n");

        assertTrue(out.contains("Invalid category: choose 1, 2 or 3."), out);
    }

    @Test
    @DisplayName("a position that is not 3 numbers shows a message and asks again")
    void invalidPositionShowsMessage() {
        String out = run(PLACES, "cafe\n1\n-8.656 41.18\ncafe\n1\nabc def ghi\n\n");

        assertTrue(out.contains("Invalid position"), out);
    }

    @Test
    @DisplayName("without the map loaded, the screen asks to load it first")
    void mapNotLoadedShowsMessage() {
        assertTrue(run(null, "").contains("Load the map first (option 8)."));
    }
}
