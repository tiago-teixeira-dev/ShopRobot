package com.example.indoor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of {@link IndoorFeatureSearch}: the selection by id range and the two trees built from it (USEI07, AC1 and AC2).
 *
 * <p>Written first (TDD, #171), before the class.</p>
 */
class IndoorFeatureSearchTest {

    private static IndoorFeature place(String id, String name, String shop) {
        return new IndoorFeature(id, "room", name, List.of(0.0), null, shop,
                new GeoPoint(-8.656, 41.180), Map.of());
    }

    private static final IndoorFeature ZARA = place("way/1", "Zara", "clothes");
    private static final IndoorFeature WORTEN = place("way/2", "Worten", "electronics");
    private static final IndoorFeature FNAC = place("way/3", "Fnac", "electronics");
    private static final IndoorFeature PRIMARK = place("way/4", "Primark", "clothes");

    private static final IndoorFeatureTree PLACES =
            IndoorFeatureTree.build(List.of(ZARA, WORTEN, FNAC, PRIMARK));

    @Test
    @DisplayName("AC1 - only the places of the id range are selected, both limits included")
    void AC1_selectsOnlyTheRange() {
        IndoorFeatureSearch search = IndoorFeatureSearch.select(PLACES, "way/2", "way/3");

        assertEquals(List.of(WORTEN, FNAC), search.getSelected());
    }

    @Test
    @DisplayName("AC2 - the name and type trees hold only the selected places")
    void AC2_treesHoldOnlySelectedPlaces() {
        IndoorFeatureSearch search = IndoorFeatureSearch.select(PLACES, "way/2", "way/3");

        assertEquals(List.of(WORTEN), search.findByName("Worten"));
        assertTrue(search.findByName("Zara").isEmpty());
        assertEquals(List.of(FNAC), search.findByPrefix("F"));
        assertEquals(2, search.findByType("electronics").size());
        assertTrue(search.findByType("clothes").isEmpty());
        assertTrue(search.findByType("clothes", 0.0).isEmpty());
    }

    @Test
    @DisplayName("AC2 - the trees reference the original places of USEI06, nothing is copied")
    void AC2_treesReferenceTheOriginalPlaces() {
        IndoorFeatureSearch search = IndoorFeatureSearch.select(PLACES, "way/1", "way/4");

        assertSame(ZARA, search.findByName("Zara").get(0));
        assertSame(PRIMARK, search.findByType("clothes", 0.0).get(1));
    }

    @Test
    @DisplayName("invalid input is refused with a clear message")
    void invalidInputIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> IndoorFeatureSearch.select(PLACES, null, "way/3"));
        assertThrows(IllegalArgumentException.class, () -> IndoorFeatureSearch.select(PLACES, "way/1", " "));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> IndoorFeatureSearch.select(PLACES, "way/3", "way/1"));
        assertEquals("Invalid range: the first id is after the second.", e.getMessage());

        IndoorFeatureSearch search = IndoorFeatureSearch.select(PLACES, "way/1", "way/4");
        assertThrows(IllegalArgumentException.class, () -> search.findByName(" "));
        assertThrows(IllegalArgumentException.class, () -> search.findByType(""));
    }
}