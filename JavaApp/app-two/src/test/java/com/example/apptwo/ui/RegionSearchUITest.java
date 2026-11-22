package com.example.apptwo.ui;

import com.example.indoor.IndoorFeatureTree;
import com.example.indoor.IndoorMapReader;
import com.example.indoor.MapReadException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the back-office option that finds the amenities and shops of a type in a 3D region
 * ({@link RegionSearchUI}, USEI09).
 */
class RegionSearchUITest {

    /** The NorteShopping map, seen from the app-two module folder. */
    private static final String REAL_MAP = "../data/export-norteshopping.geojson";

    /** Corners of a region around the whole small map, from level 0 to level 1. */
    private static final String WHOLE_MAP_0_TO_5 = "-8.6570 41.1790 0\n-8.6530 41.1820 5\n";

    @TempDir
    Path tempDir;

    /** Loads the map into the BST of option 8 (USEI06), runs the option with the typed lines and returns what was printed. */
    private static String run(Path map, String typed) throws MapReadException {
        IndoorFeatureTree places = map == null ? null
                : IndoorFeatureTree.build(new IndoorMapReader().read(map).features());
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        RegionSearchUI ui = new RegionSearchUI(
                new Scanner(new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8))),
                new PrintStream(buffer, true, StandardCharsets.UTF_8), places);
        ui.run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /** One square room of 0.0002 degrees whose lower-left corner is at (lon, lat). */
    private static String room(String id, String level, String name, String tags, double lon, double lat) {
        double size = 0.0002;
        String ring = "[[" + lon + "," + lat + "],[" + (lon + size) + "," + lat + "],["
                + (lon + size) + "," + (lat + size) + "],[" + lon + "," + (lat + size) + "],["
                + lon + "," + lat + "]]";
        return "{\"type\":\"Feature\",\"id\":\"" + id + "\",\"properties\":{\"indoor\":\"room\","
                + "\"level\":\"" + level + "\",\"name\":\"" + name + "\"," + tags + "},"
                + "\"geometry\":{\"type\":\"Polygon\",\"coordinates\":[" + ring + "]}}";
    }

    /** A small map: three restaurants (one on levels 0 and 1) and one cafe. */
    private Path smallMap() throws Exception {
        Path file = tempDir.resolve("small.geojson");
        Files.writeString(file, "{\"type\":\"FeatureCollection\",\"features\":["
                + room("way/1", "0", "Tasca", "\"amenity\":\"restaurant\"", -8.6560, 41.1800) + ","
                + room("way/2", "1", "Grill", "\"amenity\":\"restaurant\"", -8.6550, 41.1800) + ","
                + room("way/3", "0", "Cafe Central", "\"amenity\":\"cafe\"", -8.6540, 41.1800) + ","
                + room("way/4", "0;1", "Food Court", "\"amenity\":\"restaurant\"", -8.6560, 41.1810)
                + "]}");
        return file;
    }

    @Test
    @DisplayName("AC1 - the map is loaded into the 3D tree of establishments")
    void loadsTheMap() throws Exception {
        String output = run(smallMap(), "\n");

        assertTrue(output.contains("Loaded 5 establishment point(s) in 5 node(s) of a balanced 3D tree"), output);
        assertTrue(output.contains("altitude in metres"), output);
    }

    @Test
    @DisplayName("AC3/AC4 - shows each place of the type found, with its original longitude, latitude and altitude")
    void showsThePlacesFound() throws Exception {
        String output = run(smallMap(), "restaurant\n" + WHOLE_MAP_0_TO_5 + "\n");

        assertTrue(output.contains("way/1 | Tasca | amenity restaurant"), output);
        assertTrue(output.contains("way/2 | Grill | amenity restaurant"), output);
        assertTrue(output.contains("way/4 | Food Court | amenity restaurant"), output);
        assertFalse(output.contains("Cafe Central"), output);
        assertTrue(output.contains("3 place(s) found."), output);
        assertTrue(output.matches("(?s).*way/4 \\| Food Court .*\\[-8\\.65\\d+, 41\\.18\\d+, 0 m\\] "
                + "\\[-8\\.65\\d+, 41\\.18\\d+, 5 m\\].*"), output);
    }

    @Test
    @DisplayName("AC3 - only the levels inside the region are shown")
    void showsOnlyTheLevelsInside() throws Exception {
        String output = run(smallMap(), "restaurant\n-8.6570 41.1790 5\n-8.6530 41.1820 5\n\n");

        assertTrue(output.contains("way/2 | Grill"), output);
        assertTrue(output.contains("way/4 | Food Court"), output);
        assertFalse(output.contains("way/1 | Tasca"), output);
        assertFalse(output.contains(", 0 m]"), output);
        assertTrue(output.contains("2 place(s) found."), output);
    }

    @Test
    @DisplayName("AC5 - nothing found gives a clear message")
    void nothingFound() throws Exception {
        String output = run(smallMap(), "pharmacy\n" + WHOLE_MAP_0_TO_5 + "\n");

        assertTrue(output.contains("No places of type 'pharmacy' found in the region."), output);
    }

    @Test
    @DisplayName("several searches can be made before going back")
    void severalSearches() throws Exception {
        String output = run(smallMap(), "cafe\n" + WHOLE_MAP_0_TO_5 + "restaurant\n" + WHOLE_MAP_0_TO_5 + "\n");

        assertTrue(output.contains("way/3 | Cafe Central | amenity cafe"), output);
        assertTrue(output.contains("1 place(s) found."), output);
        assertTrue(output.contains("3 place(s) found."), output);
    }

    @Test
    @DisplayName("a corner that is not 3 numbers gives a clear message and the option goes on")
    void invalidCorner() throws Exception {
        String output = run(smallMap(), "restaurant\nabc 41.18 0\n"
                + "restaurant\n-8.6570 41.1790\n"
                + "cafe\n" + WHOLE_MAP_0_TO_5 + "\n");

        assertTrue(output.contains("Invalid corner: 'abc 41.18 0'"), output);
        assertTrue(output.contains("Invalid corner: '-8.6570 41.1790'"), output);
        assertTrue(output.contains("1 place(s) found."), output);
    }

    @Test
    @DisplayName("NFR01 - an invalid value gives the message of the search")
    void invalidValue() throws Exception {
        String output = run(smallMap(), "restaurant\nNaN 41.18 0\n-8.6530 41.1820 5\n\n");

        assertTrue(output.contains("Error: Corner A has an invalid value: NaN."), output);
    }

    @Test
    @DisplayName("forum 14/11 - without the BST of option 8 the option asks to load the map first")
    void mapNotLoaded() throws Exception {
        String output = run(null, "restaurant\n");

        assertTrue(output.contains("Load the map first (option 8)."), output);
        assertFalse(output.contains("place(s) found"), output);
    }

    @Test
    @DisplayName("the real map is loaded and a search over the whole centre finds restaurants")
    void realMap() throws Exception {
        String output = run(Path.of(REAL_MAP), "restaurant\n-8.6600 41.1750 -10\n-8.6500 41.1850 10\n\n");

        assertTrue(output.matches("(?s).*Loaded \\d+ establishment point\\(s\\) in \\d+ node\\(s\\).*"), output);
        assertTrue(output.matches("(?s).*\\d+ place\\(s\\) found\\..*"), output);
    }
}
