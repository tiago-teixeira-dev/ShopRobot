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
 * Tests of the tree of places by name {@link IndoorNameTree} (USEI07, AC3 and AC5).
 *
 * <p>Written first (TDD, #171), before the tree.</p>
 */
class IndoorNameTreeTest {

    private static IndoorFeature place(String id, String name) {
        return new IndoorFeature(id, "room", name, List.of(0.0), null, "clothes",
                new GeoPoint(-8.656, 41.180), Map.of());
    }

    private static final IndoorFeature BOTICARIO = place("way/1", "O Boticário");
    private static final IndoorFeature FORNO = place("way/2", "O Forno do Leitão do Zé");
    private static final IndoorFeature QUIOSQUE = place("way/3", "O Quiosque");
    private static final IndoorFeature OASIS = place("way/4", "Oásis");
    private static final IndoorFeature OUTLET = place("way/5", "Outlet");
    private static final IndoorFeature WORTEN_1 = place("way/6", "Worten");
    private static final IndoorFeature WORTEN_2 = place("way/7", "Worten");
    private static final IndoorFeature NO_NAME = place("way/8", null);

    private static final List<IndoorFeature> PLACES = List.of(
            WORTEN_1, QUIOSQUE, OASIS, NO_NAME, BOTICARIO, OUTLET, WORTEN_2, FORNO);

    @Test
    @DisplayName("AC3 - an exact name finds that place")
    void AC3_exactNameFindsOnePlace() {
        IndoorNameTree tree = IndoorNameTree.build(PLACES);

        List<IndoorFeature> found = tree.findByName("O Boticário");

        assertEquals(1, found.size());
        assertSame(BOTICARIO, found.get(0));
    }

    @Test
    @DisplayName("AC3 - the start of a name finds every place whose name starts with it, in name order")
    void AC3_prefixFindsEveryMatch() {
        IndoorNameTree tree = IndoorNameTree.build(PLACES);

        assertEquals(List.of(BOTICARIO, FORNO, QUIOSQUE), tree.findByPrefix("O "));
        assertEquals(List.of(BOTICARIO), tree.findByPrefix("O Boticário"));
    }

    @Test
    @DisplayName("AC3 - a name or a start of name that no place has gives an empty list")
    void AC3_unknownNameIsEmpty() {
        IndoorNameTree tree = IndoorNameTree.build(PLACES);

        assertTrue(tree.findByName("Zara").isEmpty());
        assertTrue(tree.findByName("O").isEmpty());
        assertTrue(tree.findByPrefix("Z").isEmpty());
    }

    @Test
    @DisplayName("AC5 - several places with the same name are all found")
    void AC5_sameNameReturnsEveryPlace() {
        IndoorNameTree tree = IndoorNameTree.build(PLACES);

        assertEquals(List.of(WORTEN_1, WORTEN_2), tree.findByName("Worten"));
    }

    @Test
    @DisplayName("places without a name are not in the name tree")
    void placesWithoutNameAreSkipped() {
        IndoorNameTree tree = IndoorNameTree.build(PLACES);

        assertEquals(6, tree.size());
        assertTrue(tree.findByPrefix("").stream().noneMatch(f -> f == NO_NAME));
    }

    @Test
    @DisplayName("the name tree is balanced")
    void treeIsBalanced() {
        List<IndoorFeature> many = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            many.add(place("way/" + i, String.format("Shop %03d", i)));
        }

        IndoorNameTree tree = IndoorNameTree.build(many);

        assertEquals(100, tree.size());
        assertTrue(tree.isBalanced());
    }
}