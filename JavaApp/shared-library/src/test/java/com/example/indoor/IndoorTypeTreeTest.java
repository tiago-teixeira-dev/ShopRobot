package com.example.indoor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of the tree of places by amenity or shop type and level {@link IndoorTypeTree} (USEI07, AC4 and AC5).
 *
 * <p>Written first (TDD, #171), before the tree.</p>
 */
class IndoorTypeTreeTest {

    private static IndoorFeature place(String id, List<Double> levels, String amenity, String shop) {
        return new IndoorFeature(id, "room", id, levels, amenity, shop,
                new GeoPoint(-8.656, 41.180), Map.of());
    }

    private static final IndoorFeature ZARA = place("way/1", List.of(0.0), null, "clothes");
    private static final IndoorFeature HM = place("way/2", List.of(1.0), null, "Clothes");
    private static final IndoorFeature PRIMARK = place("way/3", List.of(0.0, 1.0), null, "clothes");
    private static final IndoorFeature CAFE = place("way/4", List.of(1.0), "cafe", null);
    private static final IndoorFeature BAKERY_CAFE = place("way/5", List.of(0.0), "cafe", "bakery");
    private static final IndoorFeature CORRIDOR = place("way/6", List.of(0.0), null, null);

    private static final List<IndoorFeature> PLACES =
            List.of(ZARA, HM, PRIMARK, CAFE, BAKERY_CAFE, CORRIDOR);

    @Test
    @DisplayName("AC4 - a type on any level finds every place of that type")
    void AC4_typeOnAnyLevel() {
        IndoorTypeTree tree = IndoorTypeTree.build(PLACES);

        List<IndoorFeature> found = tree.findByType("clothes");

        assertEquals(3, found.size());
        assertTrue(found.containsAll(List.of(ZARA, HM, PRIMARK)));
    }

    @Test
    @DisplayName("AC4 - a type on one level finds only the places of that type on that level")
    void AC4_typeOnOneLevel() {
        IndoorTypeTree tree = IndoorTypeTree.build(PLACES);

        List<IndoorFeature> found = tree.findByType("clothes", 1.0);

        assertEquals(2, found.size());
        assertTrue(found.containsAll(List.of(HM, PRIMARK)));
        assertTrue(tree.findByType("clothes", 2.0).isEmpty());
    }

    @Test
    @DisplayName("AC4 - the type is found without caring about upper or lower case")
    void AC4_caseIsIgnored() {
        IndoorTypeTree tree = IndoorTypeTree.build(PLACES);

        assertEquals(tree.findByType("clothes"), tree.findByType("CLOTHES"));
        assertEquals(tree.findByType("clothes"), tree.findByType(" Clothes "));
    }

    @Test
    @DisplayName("AC5 - a place with an amenity and a shop is found by either type")
    void AC5_amenityAndShopBothFound() {
        IndoorTypeTree tree = IndoorTypeTree.build(PLACES);

        assertTrue(tree.findByType("cafe").contains(BAKERY_CAFE));
        assertEquals(List.of(BAKERY_CAFE), tree.findByType("bakery"));
    }

    @Test
    @DisplayName("AC5 - a place on several levels is found at each of them")
    void AC5_placeFoundAtEachLevel() {
        IndoorTypeTree tree = IndoorTypeTree.build(PLACES);

        assertTrue(tree.findByType("clothes", 0.0).contains(PRIMARK));
        assertTrue(tree.findByType("clothes", 1.0).contains(PRIMARK));
    }

    @Test
    @DisplayName("AC5 - without a level, a place on several levels appears only once")
    void AC5_noRepeatedPlaceWithoutLevel() {
        IndoorTypeTree tree = IndoorTypeTree.build(PLACES);

        long primarks = tree.findByType("clothes").stream().filter(f -> f == PRIMARK).count();

        assertEquals(1, primarks);
    }

    @Test
    @DisplayName("places without an amenity and a shop are not in the type tree; the found places are the original objects")
    void nonEstablishmentsAreSkipped() {
        IndoorTypeTree tree = IndoorTypeTree.build(PLACES);

        // keys: (bakery, 0), (cafe, 0), (cafe, 1), (clothes, 0), (clothes, 1)
        assertEquals(5, tree.size());
        assertSame(BAKERY_CAFE, tree.findByType("bakery").get(0));
    }

    @Test
    @DisplayName("the type tree is balanced")
    void treeIsBalanced() {
        List<IndoorFeature> many = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            many.add(place("way/" + i, List.of(0.0), null, String.format("type%03d", i)));
        }

        IndoorTypeTree tree = IndoorTypeTree.build(many);

        assertEquals(100, tree.size());
        assertTrue(tree.isBalanced());
    }
}