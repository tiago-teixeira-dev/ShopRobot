package com.example.indoor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance tests of the balanced tree of places {@link IndoorFeatureTree} (USEI06, AC4 and AC5).
 *
 * <p>Written first (TDD), before the tree (#167). They build the places by hand, so they do
 * not depend on the map reader, except the last test, which loads the real map.</p>
 */
class IndoorFeatureTreeTest {

    private static IndoorFeature place(String id, String name) {
        return new IndoorFeature(id, "room", name, List.of(0.0), null, "clothes",
                new GeoPoint(-8.656, 41.180), Map.of("name", name));
    }

    /** n places with ids "id-000", "id-001", ... in ascending order. */
    private static List<IndoorFeature> places(int n) {
        List<IndoorFeature> places = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            places.add(place(String.format("id-%03d", i), "Shop " + i));
        }
        return places;
    }

    private static List<String> ids(List<IndoorFeature> places) {
        List<String> ids = new ArrayList<>();
        for (IndoorFeature f : places) {
            ids.add(f.getId());
        }
        return ids;
    }

    /** Smallest possible height of a binary tree with n nodes: ceil(log2(n + 1)). */
    private static int minimumHeight(int n) {
        return 32 - Integer.numberOfLeadingZeros(n);
    }

    // ---------------------------------------------------------------- AC4

    @Test
    @DisplayName("AC4 - the tree keeps every place, ordered by id")
    void keepsEveryPlaceOrderedById() {
        List<IndoorFeature> places = places(296);

        IndoorFeatureTree tree = IndoorFeatureTree.build(places);

        assertEquals(296, tree.size());
        assertEquals(ids(places), ids(tree.inOrder()));
    }

    @Test
    @DisplayName("AC4 - the tree is balanced whatever the order of the places")
    void isBalancedInAnyOrder() {
        List<IndoorFeature> sorted = places(296);
        List<IndoorFeature> reversed = new ArrayList<>(sorted);
        Collections.reverse(reversed);
        List<IndoorFeature> shuffled = new ArrayList<>(sorted);
        Collections.shuffle(shuffled, new Random(42));

        for (List<IndoorFeature> order : List.of(sorted, reversed, shuffled)) {
            IndoorFeatureTree tree = IndoorFeatureTree.build(order);

            assertTrue(tree.isBalanced());
            assertEquals(minimumHeight(296), tree.height());
            assertEquals(ids(sorted), ids(tree.inOrder()));
        }
    }

    @Test
    @DisplayName("AC4 - small trees are balanced too")
    void smallTreesAreBalanced() {
        for (int n = 0; n <= 16; n++) {
            IndoorFeatureTree tree = IndoorFeatureTree.build(places(n));

            assertEquals(n, tree.size());
            assertTrue(tree.isBalanced(), "n = " + n);
            assertEquals(minimumHeight(n), tree.height(), "n = " + n);
        }
    }

    @Test
    @DisplayName("AC4 - building the tree does not change the given list")
    void doesNotChangeTheGivenList() {
        List<IndoorFeature> shuffled = places(20);
        Collections.shuffle(shuffled, new Random(7));
        List<IndoorFeature> copy = new ArrayList<>(shuffled);

        IndoorFeatureTree.build(shuffled);

        assertEquals(copy, shuffled);
    }

    // ---------------------------------------------------------------- AC5

    @Test
    @DisplayName("AC5 - searching an existing id returns the complete place")
    void findsAnExistingId() {
        IndoorFeature worten = new IndoorFeature("way/1368168053", "room", "Worten", List.of(0.0),
                null, "electronics", new GeoPoint(-8.6557, 41.1805), Map.of("brand", "Worten"));
        List<IndoorFeature> places = places(50);
        places.add(worten);
        Collections.shuffle(places, new Random(1));

        Optional<IndoorFeature> found = IndoorFeatureTree.build(places).findById("way/1368168053");

        assertTrue(found.isPresent());
        assertSame(worten, found.get());
        assertEquals("Worten", found.get().getProperties().get("brand"));
    }

    @Test
    @DisplayName("AC5 - every place can be found by its id")
    void findsEveryPlace() {
        List<IndoorFeature> places = places(100);
        IndoorFeatureTree tree = IndoorFeatureTree.build(places);

        for (IndoorFeature f : places) {
            assertSame(f, tree.findById(f.getId()).orElse(null), f.getId());
        }
    }

    @Test
    @DisplayName("AC5 - an id that does not exist gives a not-found result")
    void doesNotFindAMissingId() {
        IndoorFeatureTree tree = IndoorFeatureTree.build(places(10));

        assertTrue(tree.findById("way/999").isEmpty());
        assertTrue(tree.findById("").isEmpty());
        assertTrue(tree.findById(null).isEmpty());
    }

    @Test
    @DisplayName("AC5 - an empty tree finds nothing")
    void emptyTreeFindsNothing() {
        IndoorFeatureTree tree = IndoorFeatureTree.build(List.of());

        assertEquals(0, tree.size());
        assertEquals(0, tree.height());
        assertTrue(tree.findById("id-000").isEmpty());
        assertTrue(tree.inOrder().isEmpty());
    }

    @Test
    @DisplayName("AC4 - two places with the same id are refused")
    void refusesRepeatedIds() {
        List<IndoorFeature> places = places(5);
        places.add(place("id-002", "Copy"));

        assertThrows(IllegalArgumentException.class, () -> IndoorFeatureTree.build(places));
    }

    @Test
    @DisplayName("AC4/AC5 - the real map: 296 places in a balanced tree, Worten found by its id")
    void buildsTheTreeOfTheRealMap() throws Exception {
        Path file = Files.isRegularFile(Path.of("..", "data", "export-norteshopping.geojson"))
                ? Path.of("..", "data", "export-norteshopping.geojson")
                : Path.of("data", "export-norteshopping.geojson");

        IndoorFeatureTree tree = IndoorFeatureTree.build(new IndoorMapReader().read(file).features());

        assertEquals(296, tree.size());
        assertTrue(tree.isBalanced());
        assertEquals(minimumHeight(296), tree.height());
        assertEquals("Worten", tree.findById("way/1368168053").orElseThrow().getName());
    }
}
