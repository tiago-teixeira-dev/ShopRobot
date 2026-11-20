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

/** Tests of the console screen of the statistics by floor {@link FloorCountUI} (USEI08, #182). */
class FloorCountUITest {

    /** One place of the map with its floors, amenity and shop. */
    private static IndoorFeature place(String id, String name, List<Double> floors, String amenity, String shop) {
        return new IndoorFeature(id, "room", name, floors, amenity, shop,
                new GeoPoint(-8.656, 41.180), Map.of());
    }

    private static final IndoorFeatureTree MALL = IndoorFeatureTree.build(List.of(
            place("way/1", "Zara", List.of(1.0), null, "clothes"),
            place("way/2", "McDonald's", List.of(1.0), "fast_food", null),
            place("way/3", "Mango", List.of(1.0), null, "clothes"),
            place("way/4", "Starbucks", List.of(0.0), "cafe", null),
            place("way/5", "H&M", List.of(0.0, 1.0), null, "clothes"),
            place("way/6", "Corridor", List.of(0.0), null, null),
            place("way/7", "Burger King", List.of(1.0), "fast_food", null)));

    /** Runs the screen with the given input, one answer per line, and gives what it printed. */
    private static String run(IndoorFeatureTree places, String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new FloorCountUI(new Scanner(input), new PrintStream(output, true, StandardCharsets.UTF_8), places).run();
        return output.toString(StandardCharsets.UTF_8);
    }

    /** Without the map of option 8 the screen asks to load it. */
    @Test
    @DisplayName("#182 - without the map it asks to load it with option 8")
    void withoutMapAsksToLoadIt() {
        assertTrue(run(null, "0\n").contains("Load the map first (option 8)."));
    }

    /** The screen says how many counts the tree has and its height. */
    @Test
    @DisplayName("#182 - shows the size and the height of the tree")
    void showsSizeAndHeight() {
        assertTrue(run(MALL, "0\n").contains("4 count(s) in a balanced BST of height 3."));
    }

    /** Floor 1, amenity, fast_food gives 2; bank gives 0. */
    @Test
    @DisplayName("#182 - AC3 - count of one type on one floor, or 0")
    void oneCountOfAType() {
        String out = run(MALL, "1\n1\namenity\nfast_food\n1\n1\namenity\nbank\n0\n");

        assertTrue(out.contains("Count: 2"), out);
        assertTrue(out.contains("Count: 0"), out);
    }

    /** Floor 1 shows its 2 counts and the totals 2 and 3. */
    @Test
    @DisplayName("#182 - AC4 - report of one floor with the total of each category")
    void reportOfOneFloorWithTotals() {
        String out = run(MALL, "2\n1\n0\n");

        assertTrue(out.contains("amenity | fast_food | 2"), out);
        assertTrue(out.contains("shop | clothes | 3"), out);
        assertTrue(out.contains("Total amenity: 2"), out);
        assertTrue(out.contains("Total shop: 3"), out);
    }

    /** The full summary goes from floor 1 down to floor 0. */
    @Test
    @DisplayName("#182 - AC5 - full summary by floor (highest first), category and type")
    void fullSummaryInOrder() {
        String out = run(MALL, "3\n0\n");

        int first = out.indexOf("1.0 | amenity | fast_food | 2");
        int second = out.indexOf("1.0 | shop | clothes | 3");
        int third = out.indexOf("0.0 | amenity | cafe | 1");
        int fourth = out.indexOf("0.0 | shop | clothes | 1");
        assertTrue(first >= 0 && first < second && second < third && third < fourth, out);
    }

    /** A floor that is not a number is refused. */
    @Test
    @DisplayName("#182 - a level that is not a number gives a message")
    void invalidLevel() {
        assertTrue(run(MALL, "2\nabc\n0\n").contains("Invalid level."));
    }
}
