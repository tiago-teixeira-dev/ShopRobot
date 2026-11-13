package com.example.indoor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance tests of the search of amenities and shops in a 3D region {@link IndoorRegionSearch}
 * (USEI09, AC3 to AC5).
 *
 * <p>Written first (TDD), before the region search (#188). They build the places by hand, so they do not depend on the map reader. The corners are
 * [longitude, latitude, altitude in metres] (D5).</p>
 */
class IndoorRegionSearchTest {

    private static final double LON0 = -8.656;
    private static final double LAT0 = 41.18;
    /** About 8 m on x and 11 m on y. */
    private static final double STEP = 0.0001;

    private static IndoorFeature place(String id, String amenity, String shop,
                                       double longitude, double latitude, List<Double> levels) {
        return new IndoorFeature(id, "room", "Place " + id, levels, amenity, shop,
                new GeoPoint(longitude, latitude), Map.of());
    }

    private static IndoorFeature restaurant(String id, int i, int j, double level) {
        return place(id, "restaurant", null, LON0 + i * STEP, LAT0 + j * STEP, List.of(level));
    }

    private static double[] corner(double longitude, double latitude, double altitude) {
        return new double[]{longitude, latitude, altitude};
    }

    /** A region around the cells 0 to 2 of the grid, from altitude lowZ to highZ. */
    private static double[] low(double lowZ) {
        return corner(LON0 - STEP / 2, LAT0 - STEP / 2, lowZ);
    }

    private static double[] high(double highZ) {
        return corner(LON0 + 2.5 * STEP, LAT0 + 2.5 * STEP, highZ);
    }

    private static List<String> ids(List<IndoorFeature> places) {
        List<String> ids = new ArrayList<>();
        for (IndoorFeature f : places) {
            ids.add(f.getId());
        }
        return ids;
    }

    // ---------------------------------------------------------------- AC3

    @Test
    @DisplayName("AC3 - the two corners give the same result in any order")
    void cornersInAnyOrder() {
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(
                restaurant("way/1", 1, 1, 0), restaurant("way/2", 1, 2, 1), restaurant("way/3", 5, 5, 0)));
        double[] a = low(0);
        double[] b = high(5);
        // the same box, with the lowest and highest values mixed between the two corners
        double[] mixedA = corner(b[0], a[1], b[2]);
        double[] mixedB = corner(a[0], b[1], a[2]);

        List<String> expected = List.of("way/1", "way/2");
        assertEquals(expected, ids(search.find("restaurant", a, b)));
        assertEquals(expected, ids(search.find("restaurant", b, a)));
        assertEquals(expected, ids(search.find("restaurant", mixedA, mixedB)));
    }

    @Test
    @DisplayName("AC3 - the region can include several levels")
    void regionOverSeveralLevels() {
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(
                restaurant("way/0", 1, 1, 0), restaurant("way/1", 1, 1, 1), restaurant("way/2", 1, 1, 2)));

        assertEquals(List.of("way/0", "way/1"), ids(search.find("restaurant", low(0), high(5))));
        assertEquals(List.of("way/0"), ids(search.find("restaurant", low(0), high(0))));
        assertEquals(List.of("way/0", "way/1", "way/2"), ids(search.find("restaurant", low(-5), high(10))));
    }

    // ---------------------------------------------------------------- AC4

    @Test
    @DisplayName("AC4 - only the places of the given type are returned")
    void onlyTheGivenType() {
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(
                restaurant("way/1", 1, 1, 0),
                place("way/2", "cafe", null, LON0 + STEP, LAT0 + 2 * STEP, List.of(0.0)),
                place("way/3", null, "clothes", LON0 + 2 * STEP, LAT0 + STEP, List.of(0.0))));

        assertEquals(List.of("way/1"), ids(search.find("restaurant", low(0), high(0))));
        assertEquals(List.of("way/2"), ids(search.find("cafe", low(0), high(0))));
    }

    @Test
    @DisplayName("AC4 - the type matches the amenity or the shop value")
    void typeMatchesAmenityOrShop() {
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(
                place("way/1", "ice_cream", null, LON0 + STEP, LAT0 + STEP, List.of(0.0)),
                place("way/2", null, "ice_cream", LON0 + 2 * STEP, LAT0 + STEP, List.of(0.0))));

        assertEquals(List.of("way/1", "way/2"), ids(search.find("ice_cream", low(0), high(0))));
    }

    @Test
    @DisplayName("AC4 - upper and lower case count: Restaurant does not match restaurant")
    void typeIsCaseSensitive() {
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(restaurant("way/1", 1, 1, 0)));

        assertTrue(search.find("Restaurant", low(0), high(0)).isEmpty());
    }

    @Test
    @DisplayName("AC4 - a place whose area crosses the region but whose location point is outside is not returned")
    void locationOutsideIsNotReturned() {
        // the polygon of way/2 would cross the region; only its location point (just outside) counts
        IndoorFeature inside = restaurant("way/1", 1, 1, 0);
        IndoorFeature outside = place("way/2", "restaurant", null,
                LON0 + 2.6 * STEP, LAT0 + STEP, List.of(0.0));
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(inside, outside));

        assertEquals(List.of("way/1"), ids(search.find("restaurant", low(0), high(0))));
    }

    // ---------------------------------------------------------------- AC5

    @Test
    @DisplayName("AC5 - a place on 2 levels, both inside the region, is returned once")
    void placeOnTwoLevelsIsReturnedOnce() {
        IndoorFeature foodCourt = place("way/1", "restaurant", null,
                LON0 + STEP, LAT0 + STEP, List.of(0.0, 1.0));
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(foodCourt));

        List<IndoorFeature> found = search.find("restaurant", low(0), high(5));

        assertEquals(1, found.size());
        assertSame(foodCourt, found.get(0));
    }

    @Test
    @DisplayName("AC5 - the result is sorted by id")
    void resultIsSortedById() {
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(
                restaurant("way/3", 0, 0, 0), restaurant("way/1", 2, 2, 0), restaurant("way/2", 1, 1, 0)));

        assertEquals(List.of("way/1", "way/2", "way/3"), ids(search.find("restaurant", low(0), high(0))));
    }

    @Test
    @DisplayName("AC5 - a place whose amenity and shop both match the type is returned once")
    void amenityAndShopBothMatchingIsReturnedOnce() {
        IndoorFeature iceCream = place("way/1", "ice_cream", "ice_cream", LON0 + STEP, LAT0 + STEP, List.of(0.0));
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(iceCream));

        assertEquals(List.of("way/1"), ids(search.find("ice_cream", low(0), high(0))));
    }

    @Test
    @DisplayName("AC3 - a decimal level is at 5 m per level: level 0.5 is at 2.5 m")
    void decimalLevelAltitude() {
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(
                restaurant("way/1", 1, 1, 0.5), restaurant("way/2", 1, 1, 1)));

        assertEquals(List.of("way/1"), ids(search.find("restaurant", low(2.5), high(2.5))));
        assertEquals(List.of("way/1"), ids(search.find("restaurant", low(1), high(4))));
    }

    @Test
    @DisplayName("AC4 - findPoints gives one point per level found, with its altitude, sorted by id and altitude")
    void findPointsGivesTheLevelsFound() {
        IndoorFeature foodCourt = place("way/2", "restaurant", null, LON0 + STEP, LAT0 + STEP, List.of(0.0, 1.0, 2.0));
        IndoorFeature other = restaurant("way/1", 1, 2, 1);
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(foodCourt, other));

        List<IndoorPoint> points = search.findPoints("restaurant", low(0), high(5));

        assertEquals(3, points.size());
        assertSame(other, points.get(0).feature());
        assertSame(foodCourt, points.get(1).feature());
        assertEquals(0.0, points.get(1).z(), 1e-9);
        assertSame(foodCourt, points.get(2).feature());
        assertEquals(5.0, points.get(2).z(), 1e-9);
    }

    @Test
    @DisplayName("AC5 - nothing matches: the result is an empty list")
    void nothingMatchesGivesEmptyList() {
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(restaurant("way/1", 1, 1, 0)));

        List<IndoorFeature> otherType = search.find("pharmacy", low(0), high(0));
        List<IndoorFeature> otherLevel = search.find("restaurant", low(5), high(10));

        assertNotNull(otherType);
        assertTrue(otherType.isEmpty());
        assertNotNull(otherLevel);
        assertTrue(otherLevel.isEmpty());
    }

    @Test
    @DisplayName("AC5 - an empty map gives an empty list")
    void emptyMapGivesEmptyList() {
        IndoorRegionSearch search = new IndoorRegionSearch(List.of());

        List<IndoorFeature> found = search.find("restaurant", low(0), high(5));

        assertNotNull(found);
        assertTrue(found.isEmpty());
    }

    // ---------------------------------------------------------------- NFR01

    @Test
    @DisplayName("NFR01 - invalid arguments throw IllegalArgumentException")
    void invalidArgumentsAreRejected() {
        IndoorRegionSearch search = new IndoorRegionSearch(List.of(restaurant("way/1", 1, 1, 0)));
        double[] a = low(0);
        double[] b = high(5);

        assertThrows(IllegalArgumentException.class, () -> search.find(null, a, b));
        assertThrows(IllegalArgumentException.class, () -> search.find("", a, b));
        assertThrows(IllegalArgumentException.class, () -> search.find("   ", a, b));
        assertThrows(IllegalArgumentException.class, () -> search.find("restaurant", null, b));
        assertThrows(IllegalArgumentException.class, () -> search.find("restaurant", a, null));
        assertThrows(IllegalArgumentException.class, () -> search.find("restaurant", new double[]{LON0, LAT0}, b));
        assertThrows(IllegalArgumentException.class, () -> search.find("restaurant", a, new double[]{LON0, LAT0, 0, 1}));
        assertThrows(IllegalArgumentException.class, () -> search.find("restaurant", corner(Double.NaN, LAT0, 0), b));
        assertThrows(IllegalArgumentException.class,
                () -> search.find("restaurant", a, corner(LON0, Double.POSITIVE_INFINITY, 0)));
    }
}
