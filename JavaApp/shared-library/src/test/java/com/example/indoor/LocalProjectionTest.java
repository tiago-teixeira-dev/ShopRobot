package com.example.indoor;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests of the conversion of longitude and latitude to metres {@link LocalProjection}
 * (USEI09, decision D4).
 *
 * <p>Written first (TDD), before the projection (#186).</p>
 */
class LocalProjectionTest {

    /** Tolerance of the distances, in metres. */
    private static final double DELTA = 0.01;

    private static final double REF_LONGITUDE = -8.656;
    private static final double REF_LATITUDE = 41.18;

    private final LocalProjection projection = new LocalProjection(REF_LONGITUDE, REF_LATITUDE);

    private static IndoorFeature place(String id, double longitude, double latitude) {
        return new IndoorFeature(id, "room", "Shop " + id, List.of(0.0), null, "clothes",
                new GeoPoint(longitude, latitude), Map.of());
    }

    @Test
    @DisplayName("D4 - the reference point is (0, 0)")
    void referencePointIsTheOrigin() {
        assertEquals(0.0, projection.x(REF_LONGITUDE), DELTA);
        assertEquals(0.0, projection.y(REF_LATITUDE), DELTA);
    }

    @Test
    @DisplayName("D4 - +0.001 degrees of longitude at latitude 41.18 is about 83.69 m on x and 0 on y")
    void oneThousandthOfLongitude() {
        assertEquals(83.69, projection.x(REF_LONGITUDE + 0.001), DELTA);
        assertEquals(0.0, projection.y(REF_LATITUDE), DELTA);
    }

    @Test
    @DisplayName("D4 - +0.001 degrees of latitude is about 111.19 m on y and 0 on x")
    void oneThousandthOfLatitude() {
        assertEquals(111.19, projection.y(REF_LATITUDE + 0.001), DELTA);
        assertEquals(0.0, projection.x(REF_LONGITUDE), DELTA);
    }

    @Test
    @DisplayName("D4 - a point south-west of the reference gives negative values")
    void southWestIsNegative() {
        assertEquals(-83.69, projection.x(REF_LONGITUDE - 0.001), DELTA);
        assertEquals(-111.19, projection.y(REF_LATITUDE - 0.001), DELTA);
    }

    @Test
    @DisplayName("D4 - of(places) uses the lowest longitude and the lowest latitude")
    void ofUsesTheLowestLongitudeAndLatitude() {
        // the lowest longitude and the lowest latitude come from different places
        List<IndoorFeature> places = List.of(
                place("a", -8.655, 41.180),
                place("b", -8.656, 41.181),
                place("c", -8.654, 41.182));

        LocalProjection fromPlaces = LocalProjection.of(places);

        assertEquals(0.0, fromPlaces.x(-8.656), DELTA);
        assertEquals(0.0, fromPlaces.y(41.180), DELTA);
        assertTrue(fromPlaces.x(-8.655) > 0);
        assertTrue(fromPlaces.y(41.181) > 0);
    }

    @Test
    @DisplayName("D4 - of(a single place) uses that place as the reference, so it is at (0, 0)")
    void ofSinglePlaceIsTheOrigin() {
        IndoorFeature only = place("a", -8.6557, 41.1805);

        LocalProjection fromPlace = LocalProjection.of(List.of(only));

        assertEquals(0.0, fromPlace.x(only.getLocation().longitude()), DELTA);
        assertEquals(0.0, fromPlace.y(only.getLocation().latitude()), DELTA);
    }

    @Test
    @DisplayName("D4 - of(an empty list) uses the reference (0, 0)")
    void ofEmptyListUsesZero() {
        LocalProjection empty = LocalProjection.of(List.of());

        assertEquals(0.0, empty.x(0.0), DELTA);
        assertEquals(0.0, empty.y(0.0), DELTA);
        // at latitude 0, cos(0) = 1: one thousandth of a degree is the same on both axes
        assertEquals(111.19, empty.x(0.001), DELTA);
        assertEquals(111.19, empty.y(0.001), DELTA);
    }
}
