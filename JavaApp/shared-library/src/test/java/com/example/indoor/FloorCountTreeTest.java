package com.example.indoor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.example.indoor.FloorCount.AMENITY;
import static com.example.indoor.FloorCount.SHOP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Acceptance tests of USEI08, written first (TDD) and disabled until the tree is done. */
@Disabled("USEI08 in progress: enabled in #179 to #181")
class FloorCountTreeTest {

    private IndoorFeatureTree mall;

    /** One place of the map with its floors, amenity and shop. */
    private static IndoorFeature place(String id, String name, List<Double> floors, String amenity, String shop) {
        return new IndoorFeature(id, "room", name, floors, amenity, shop,
                new GeoPoint(-8.656, 41.180), Map.of("name", name));
    }

    /** The 7 places of the example: H&M on two floors, a corridor with no amenity or shop. */
    @BeforeEach
    void loadMall() {
        mall = IndoorFeatureTree.build(List.of(
                place("way/1", "Zara", List.of(1.0), null, "clothes"),
                place("way/2", "McDonald's", List.of(1.0), "fast_food", null),
                place("way/3", "Mango", List.of(1.0), null, "clothes"),
                place("way/4", "Starbucks", List.of(0.0), "cafe", null),
                place("way/5", "H&M", List.of(0.0, 1.0), null, "clothes"),
                place("way/6", "Corridor", List.of(0.0), null, null),
                place("way/7", "Burger King", List.of(1.0), "fast_food", null)));
    }

    /** Text of each count, to compare whole lists. */
    private static List<String> asText(List<FloorCount> counts) {
        List<String> lines = new ArrayList<>();
        for (FloorCount c : counts) {
            lines.add(c.toString());
        }
        return lines;
    }

    // ---------------------------------------------------------------- AC1

    /** McDonald's and Burger King give 2; Zara, Mango and H&M give 3. */
    @Test
    @DisplayName("AC1 - places with the same floor, category and type add up")
    void sameFloorCategoryAndTypeAddUp() {
        FloorCountTree stats = FloorCountTree.from(mall);

        assertEquals(2, stats.countOf(1.0, AMENITY, "fast_food"));
        assertEquals(3, stats.countOf(1.0, SHOP, "clothes"));
    }

    /** H&M is on floors 0 and 1, so it counts on both. */
    @Test
    @DisplayName("AC1 - a place on two floors counts once on each floor")
    void placeOnTwoFloorsCountsOnEach() {
        FloorCountTree stats = FloorCountTree.from(mall);

        assertEquals(1, stats.countOf(0.0, SHOP, "clothes"));
        assertEquals(3, stats.countOf(1.0, SHOP, "clothes"));
    }

    /** A bookshop with a cafe counts as amenity and as shop. */
    @Test
    @DisplayName("AC1 - a place with amenity and shop counts in both categories")
    void placeWithAmenityAndShopCountsInBoth() {
        IndoorFeatureTree bookshop = IndoorFeatureTree.build(List.of(
                place("way/9", "Bertrand", List.of(0.0), "cafe", "books")));

        FloorCountTree stats = FloorCountTree.from(bookshop);

        assertEquals(1, stats.countOf(0.0, AMENITY, "cafe"));
        assertEquals(1, stats.countOf(0.0, SHOP, "books"));
    }

    /** The corridor is not counted, so the 7 places give 4 counts. */
    @Test
    @DisplayName("AC1 - a place with no amenity and no shop is not counted")
    void placeWithoutAmenityOrShopIsLeftOut() {
        FloorCountTree stats = FloorCountTree.from(mall);

        assertEquals(4, stats.size());
    }

    // ---------------------------------------------------------------- AC2

    /** 120 places on 5 floors with 24 types still give a balanced tree. */
    @Test
    @DisplayName("AC2 - the tree is balanced, even with many counts")
    void treeIsBalanced() {
        List<IndoorFeature> manyPlaces = new ArrayList<>();
        for (int i = 0; i < 120; i++) {
            manyPlaces.add(place(String.format("way/%03d", i), "Place " + i,
                    List.of((double) (i % 5) - 2), null, "type" + (i % 24)));
        }

        FloorCountTree stats = FloorCountTree.from(IndoorFeatureTree.build(manyPlaces));

        assertTrue(stats.isBalanced());
    }

    /** The first count is from floor 1 and the last from floor 0. */
    @Test
    @DisplayName("AC2 - the highest floor comes first")
    void highestFloorFirst() {
        List<FloorCount> ordered = FloorCountTree.from(mall).inOrder();

        assertEquals(1.0, ordered.get(0).getLevel());
        assertEquals(0.0, ordered.get(ordered.size() - 1).getLevel());
    }

    // ---------------------------------------------------------------- AC3

    /** A type, a floor or a category with nothing gives 0. */
    @Test
    @DisplayName("AC3 - a type that the floor does not have gives 0")
    void missingTypeGivesZero() {
        FloorCountTree stats = FloorCountTree.from(mall);

        assertEquals(0, stats.countOf(1.0, AMENITY, "bank"));
        assertEquals(0, stats.countOf(5.0, SHOP, "clothes"));
        assertEquals(0, stats.countOf(1.0, SHOP, "fast_food"));
    }

    /** "Fast_food" is not "fast_food". */
    @Test
    @DisplayName("AC3 - the type is compared case-sensitively, as the statement says")
    void typeIsCaseSensitive() {
        FloorCountTree stats = FloorCountTree.from(mall);

        assertEquals(0, stats.countOf(1.0, AMENITY, "Fast_food"));
    }

    // ---------------------------------------------------------------- AC4

    /** Floor 1: fast_food 2 and clothes 3, totals 2 and 3. */
    @Test
    @DisplayName("AC4 - the report of one floor has every count and the total of each category")
    void floorReportWithTotals() {
        FloorCountTree stats = FloorCountTree.from(mall);

        assertEquals(List.of("1.0 amenity fast_food = 2", "1.0 shop clothes = 3"),
                asText(stats.floorReport(1.0)));
        assertEquals(2, stats.categoryTotal(1.0, AMENITY));
        assertEquals(3, stats.categoryTotal(1.0, SHOP));
    }

    /** Floor 7 does not exist: empty report and totals of 0. */
    @Test
    @DisplayName("AC4 - a floor with no establishments gives an empty report and totals of 0")
    void emptyFloorReport() {
        FloorCountTree stats = FloorCountTree.from(mall);

        assertTrue(stats.floorReport(7.0).isEmpty());
        assertEquals(0, stats.categoryTotal(7.0, SHOP));
    }

    // ---------------------------------------------------------------- AC5

    /** The 4 counts in the order of the statement. */
    @Test
    @DisplayName("AC5 - the in-order traversal gives floor (descending), category and type")
    void inOrderGivesTheFullSummary() {
        FloorCountTree stats = FloorCountTree.from(mall);

        assertEquals(List.of(
                "1.0 amenity fast_food = 2",
                "1.0 shop clothes = 3",
                "0.0 amenity cafe = 1",
                "0.0 shop clothes = 1"), asText(stats.inOrder()));
    }

    /** The places of USEI06 are the same before and after. */
    @Test
    @DisplayName("AC5 - the tree of USEI06 is not changed")
    void originalTreeIsNotChanged() {
        List<IndoorFeature> before = mall.inOrder();

        FloorCountTree.from(mall);

        assertEquals(7, mall.size());
        assertEquals(before, mall.inOrder());
    }

    // ---------------------------------------------------------------- real map

    /** NorteShopping: 84 counts, 52 clothes shops and 16 restaurants on floor 1, 1 cinema on floor 2. */
    @Test
    @DisplayName("Real map - counts of NorteShopping in a balanced tree")
    void countsOfTheRealMap() throws Exception {
        Path file = Files.isRegularFile(Path.of("..", "data", "export-norteshopping.geojson"))
                ? Path.of("..", "data", "export-norteshopping.geojson")
                : Path.of("data", "export-norteshopping.geojson");
        IndoorFeatureTree norte = IndoorFeatureTree.build(new IndoorMapReader().read(file).features());

        FloorCountTree stats = FloorCountTree.from(norte);

        assertEquals(84, stats.size());
        assertTrue(stats.isBalanced());
        assertEquals(52, stats.countOf(1.0, SHOP, "clothes"));
        assertEquals(16, stats.countOf(1.0, AMENITY, "restaurant"));
        assertEquals(1, stats.countOf(2.0, AMENITY, "cinema"));
    }
}
