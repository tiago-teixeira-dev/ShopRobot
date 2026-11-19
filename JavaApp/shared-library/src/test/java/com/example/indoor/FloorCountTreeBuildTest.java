package com.example.indoor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of the balanced tree of USEI08 (#180): size, height and balance. */
class FloorCountTreeBuildTest {

    /** One place of the map with its floors, amenity and shop. */
    private static IndoorFeature place(String id, String name, List<Double> floors, String amenity, String shop) {
        return new IndoorFeature(id, "room", name, floors, amenity, shop,
                new GeoPoint(-8.656, 41.180), Map.of("name", name));
    }

    /** Smallest possible height of a binary tree with n nodes: ceil(log2(n + 1)). */
    private static int minimumHeight(int n) {
        return 32 - Integer.numberOfLeadingZeros(n);
    }

    /** The 7 places of the example give 4 counts in a balanced tree of height 3. */
    @Test
    @DisplayName("#180 - the example gives a balanced tree of minimum height")
    void exampleGivesBalancedTree() {
        IndoorFeatureTree mall = IndoorFeatureTree.build(List.of(
                place("way/1", "Zara", List.of(1.0), null, "clothes"),
                place("way/2", "McDonald's", List.of(1.0), "fast_food", null),
                place("way/3", "Mango", List.of(1.0), null, "clothes"),
                place("way/4", "Starbucks", List.of(0.0), "cafe", null),
                place("way/5", "H&M", List.of(0.0, 1.0), null, "clothes"),
                place("way/6", "Corridor", List.of(0.0), null, null),
                place("way/7", "Burger King", List.of(1.0), "fast_food", null)));

        FloorCountTree stats = FloorCountTree.from(mall);

        assertEquals(4, stats.size());
        assertEquals(minimumHeight(4), stats.height());
        assertTrue(stats.isBalanced());
    }

    /** 120 places on 5 floors with 24 types give 120 counts in a tree of height 7. */
    @Test
    @DisplayName("#180 - many counts still give a balanced tree of minimum height")
    void manyCountsGiveBalancedTree() {
        List<IndoorFeature> manyPlaces = new ArrayList<>();
        for (int i = 0; i < 120; i++) {
            manyPlaces.add(place(String.format("way/%03d", i), "Place " + i,
                    List.of((double) (i % 5) - 2), null, "type" + (i % 24)));
        }

        FloorCountTree stats = FloorCountTree.from(IndoorFeatureTree.build(manyPlaces));

        assertEquals(120, stats.size());
        assertEquals(minimumHeight(120), stats.height());
        assertTrue(stats.isBalanced());
    }

    /** No places give an empty tree. */
    @Test
    @DisplayName("#180 - no places give an empty tree")
    void noPlacesGiveEmptyTree() {
        FloorCountTree stats = FloorCountTree.from(IndoorFeatureTree.build(List.of()));

        assertEquals(0, stats.size());
        assertEquals(0, stats.height());
        assertTrue(stats.isBalanced());
    }

    /** NorteShopping: 84 counts in a balanced tree of height 7. */
    @Test
    @DisplayName("#180 - the real map gives 84 counts in a balanced tree")
    void realMapGivesBalancedTree() throws Exception {
        Path file = Files.isRegularFile(Path.of("..", "data", "export-norteshopping.geojson"))
                ? Path.of("..", "data", "export-norteshopping.geojson")
                : Path.of("data", "export-norteshopping.geojson");
        IndoorFeatureTree norte = IndoorFeatureTree.build(new IndoorMapReader().read(file).features());

        FloorCountTree stats = FloorCountTree.from(norte);

        assertEquals(84, stats.size());
        assertEquals(minimumHeight(84), stats.height());
        assertTrue(stats.isBalanced());
    }
}
