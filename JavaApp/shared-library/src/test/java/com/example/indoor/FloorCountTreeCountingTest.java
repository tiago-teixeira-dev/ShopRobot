package com.example.indoor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests of the counting step of USEI08 (#179), before the tree is built. */
class FloorCountTreeCountingTest {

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

    /** The 7 places give 4 counts, by floor (highest first), category and type. */
    @Test
    @DisplayName("#179 - one count per floor, category and type, in order")
    void oneCountPerFloorCategoryAndType() {
        assertEquals(List.of(
                "1.0 amenity fast_food = 2",
                "1.0 shop clothes = 3",
                "0.0 amenity cafe = 1",
                "0.0 shop clothes = 1"), asText(FloorCountTree.countByFloor(mall)));
    }

    /** A place with amenity and shop counts in both categories. */
    @Test
    @DisplayName("#179 - amenity and shop of the same place are both counted")
    void amenityAndShopBothCounted() {
        IndoorFeatureTree bookshop = IndoorFeatureTree.build(List.of(
                place("way/9", "Bertrand", List.of(0.0), "cafe", "books")));

        assertEquals(List.of("0.0 amenity cafe = 1", "0.0 shop books = 1"),
                asText(FloorCountTree.countByFloor(bookshop)));
    }

    /** No places give no counts. */
    @Test
    @DisplayName("#179 - an empty tree gives no counts")
    void emptyTreeGivesNoCounts() {
        assertTrue(FloorCountTree.countByFloor(IndoorFeatureTree.build(List.of())).isEmpty());
    }

    /** The places of USEI06 are the same before and after counting. */
    @Test
    @DisplayName("#179 - the tree of USEI06 is not changed")
    void originalTreeIsNotChanged() {
        List<IndoorFeature> before = mall.inOrder();

        FloorCountTree.countByFloor(mall);

        assertEquals(before, mall.inOrder());
    }
}
