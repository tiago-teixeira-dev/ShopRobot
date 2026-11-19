package com.example.indoor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Acceptance tests of the nearest search {@link IndoorNearestSearch} (USEI10, AC1 to AC6).
 *
 * <p>Written first (TDD, #193). All the places are on the same latitude, east of the
 * position of the customer: 0.0001 degrees of longitude is about 8.4 m.</p>
 */
class IndoorNearestSearchTest {

    private static final double LON = -8.656;
    private static final double LAT = 41.180;

    /**
     * The customer, at the reference point, on level 0.
     */
    private static final double[] HERE = {LON, LAT, 0.0};

    private static IndoorFeature place(String id, double eastOfHere, List<Double> levels,
                                       String amenity, String shop) {
        return new IndoorFeature(id, "room", id, levels, amenity, shop,
                new GeoPoint(LON + eastOfHere, LAT), Map.of());
    }

    /**
     * cafe on level 0, about 8.4 m away
     */
    private static final IndoorFeature CAFE_NEAR = place("way/1", 0.00010, List.of(0.0), "cafe", null);
    /**
     * cafe on level 0, about 84 m away
     */
    private static final IndoorFeature CAFE_FAR = place("way/2", 0.00100, List.of(0.0), "cafe", null);
    /**
     * cafe right above the customer, on level 1: 5 m away
     */
    private static final IndoorFeature CAFE_UPSTAIRS = place("way/3", 0.0, List.of(1.0), "cafe", null);
    /**
     * pharmacy as a shop, about 17 m away
     */
    private static final IndoorFeature PHARMACY_SHOP = place("way/4", 0.00020, List.of(0.0), null, "pharmacy");
    /**
     * pharmacy as an amenity, about 34 m away
     */
    private static final IndoorFeature PHARMACY_AMENITY = place("way/5", 0.00040, List.of(0.0), "pharmacy", null);
    /**
     * bookshop on levels 0 and 2, about 25 m away
     */
    private static final IndoorFeature BOOKS = place("way/6", 0.00030, List.of(0.0, 2.0), null, "books");
    /**
     * two toy shops at the same point, about 42 m away
     */
    private static final IndoorFeature TOYS_A = place("way/20", 0.00050, List.of(0.0), null, "toys");
    private static final IndoorFeature TOYS_B = place("way/21", 0.00050, List.of(0.0), null, "toys");
    /**
     * a corridor where the customer is: not an establishment
     */
    private static final IndoorFeature CORRIDOR = place("way/9", 0.0, List.of(0.0), null, null);

    private static final List<IndoorFeature> PLACES = List.of(CAFE_NEAR, CAFE_FAR, CAFE_UPSTAIRS,
            PHARMACY_SHOP, PHARMACY_AMENITY, BOOKS, TOYS_B, TOYS_A, CORRIDOR);

    @Test
    @DisplayName("AC1 - only establishments are in the tree, one point per level")
    void AC1_onlyEstablishmentsAreSearched() {
        IndoorNearestSearch search = IndoorNearestSearch.of(PLACES);

        // 8 establishments, the bookshop on 2 levels: 9 points; the corridor is not there
        assertEquals(9, search.getTree().size());
    }

    @Test
    @DisplayName("AC2 - a place on several levels is found at the level closest to the customer, as the original place")
    void AC2_placeFoundAtEachLevel() {
        IndoorNearestSearch search = IndoorNearestSearch.of(PLACES);

        NearestPlace onLevel2 = search.find(new double[]{LON + 0.00030, LAT, 10.0}, "books", PlaceCategory.SHOP).orElseThrow();
        NearestPlace onLevel0 = search.find(new double[]{LON + 0.00030, LAT, 0.0}, "books", PlaceCategory.SHOP).orElseThrow();

        assertSame(BOOKS, onLevel2.place());
        assertEquals(10.0, onLevel2.altitude());
        assertEquals(0.0, onLevel2.distance(), 1e-9);
        assertEquals(0.0, onLevel0.altitude());
    }

    @Test
    @DisplayName("AC2 - places at the same point: the one with the smallest id is returned")
    void AC2_samePointGivesTheSmallestId() {
        IndoorNearestSearch search = IndoorNearestSearch.of(PLACES);

        assertSame(TOYS_A, search.find(HERE, "toys", PlaceCategory.SHOP).orElseThrow().place());
    }

    @Test
    @DisplayName("AC3 - the category decides if the type is looked for in the amenity, the shop or both")
    void AC3_categoryFiltersAmenityShopOrBoth() {
        IndoorNearestSearch search = IndoorNearestSearch.of(PLACES);

        assertSame(PHARMACY_SHOP, search.find(HERE, "pharmacy", PlaceCategory.SHOP).orElseThrow().place());
        assertSame(PHARMACY_AMENITY, search.find(HERE, "pharmacy", PlaceCategory.AMENITY).orElseThrow().place());
        assertSame(PHARMACY_SHOP, search.find(HERE, "pharmacy", PlaceCategory.BOTH).orElseThrow().place());
        assertTrue(search.find(HERE, "cafe", PlaceCategory.SHOP).isEmpty());
    }

    @Test
    @DisplayName("AC4 - a place on another level wins when it is closer in 3D")
    void AC4_nearestOnAnyLevel() {
        IndoorNearestSearch search = IndoorNearestSearch.of(PLACES);

        NearestPlace nearest = search.find(HERE, "cafe", PlaceCategory.AMENITY).orElseThrow();

        // the cafe upstairs is 5 m away, the one on the same level about 8.4 m
        assertSame(CAFE_UPSTAIRS, nearest.place());
        assertEquals(5.0, nearest.altitude());
        assertEquals(5.0, nearest.distance(), 1e-9);
    }

    @Test
    @DisplayName("AC5 - the type must match exactly, upper and lower case count")
    void AC5_exactType() {
        IndoorNearestSearch search = IndoorNearestSearch.of(PLACES);

        assertTrue(search.find(HERE, "Cafe", PlaceCategory.BOTH).isEmpty());
        assertTrue(search.find(HERE, "CAFE", PlaceCategory.BOTH).isEmpty());
        assertTrue(search.find(HERE, "cafe", PlaceCategory.BOTH).isPresent());
    }

    @Test
    @DisplayName("AC6 - no place of the type gives an empty result and the tree is not changed")
    void AC6_nothingFound() {
        IndoorNearestSearch search = IndoorNearestSearch.of(PLACES);
        int size = search.getTree().size();
        int nodes = search.getTree().nodeCount();

        Optional<NearestPlace> found = search.find(HERE, "spa", PlaceCategory.BOTH);

        assertTrue(found.isEmpty());
        assertEquals(size, search.getTree().size());
        assertEquals(nodes, search.getTree().nodeCount());
    }

    @Test
    @DisplayName("invalid input is refused with a clear message")
    void invalidInputIsRefused() {
        IndoorNearestSearch search = IndoorNearestSearch.of(PLACES);

        assertThrows(IllegalArgumentException.class, () -> search.find(null, "cafe", PlaceCategory.BOTH));
        assertThrows(IllegalArgumentException.class, () -> search.find(new double[]{LON, LAT}, "cafe", PlaceCategory.BOTH));
        assertThrows(IllegalArgumentException.class, () -> search.find(new double[]{LON, LAT, Double.NaN}, "cafe", PlaceCategory.BOTH));
        assertThrows(IllegalArgumentException.class, () -> search.find(HERE, " ", PlaceCategory.BOTH));
        assertThrows(IllegalArgumentException.class, () -> search.find(HERE, "cafe", null));
    }
}