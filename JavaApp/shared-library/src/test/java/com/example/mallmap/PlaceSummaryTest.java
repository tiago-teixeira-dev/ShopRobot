package com.example.mallmap;

import com.example.indoor.GeoPoint;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance tests of the summary of the imported places {@link PlaceSummary} (USLP07, AC5).
 *
 * <p>Written first (TDD), before the summary (#126).</p>
 */
@Disabled("USLP07 in progress: enabled in #126")
class PlaceSummaryTest {

    private static final GeoPoint POINT = new GeoPoint(-8.656, 41.180);

    private static MallPlace place(String id, String type, String category, Double... levels) {
        return new MallPlace(id, id, type, category, List.of(levels), POINT);
    }

    /** Two shops and a craft on level 0, an amenity on 0.5 and 1.5, an elevator from -2 to 1. */
    private static final List<MallPlace> PLACES = List.of(
            place("way/1", MallPlace.SHOP, "electronics", 0.0),
            place("way/2", MallPlace.SHOP, "clothes", 0.0),
            place("way/3", MallPlace.CRAFT, "electronics_repair", 0.0),
            place("way/4", MallPlace.AMENITY, "toilets", 0.5),
            place("way/5", MallPlace.AMENITY, "restaurant", 1.5),
            place("way/6", MallPlace.ELEVATOR, "elevator", -2.0, -1.0, 0.0, 1.0));

    @Test
    @DisplayName("AC5 - the summary has the levels with places, in ascending order")
    void levelsInOrder() {
        assertEquals(new TreeSet<>(List.of(-2.0, 0.0, 0.5, 1.5)), PlaceSummary.of(PLACES).levels());
    }

    @Test
    @DisplayName("AC5 - each level has the total per type")
    void totalPerType() {
        PlaceSummary summary = PlaceSummary.of(PLACES);

        assertEquals(new TreeMap<>(Map.of("craft", 1, "shop", 2)), summary.byType(0.0));
        assertEquals(new TreeMap<>(Map.of("amenity", 1)), summary.byType(0.5));
        assertEquals(new TreeMap<>(Map.of("elevator", 1)), summary.byType(-2.0));
    }

    @Test
    @DisplayName("AC5 - each level has the total per category")
    void totalPerCategory() {
        PlaceSummary summary = PlaceSummary.of(PLACES);

        assertEquals(new TreeMap<>(Map.of("clothes", 1, "electronics", 1, "electronics_repair", 1)),
                summary.byCategory(0.0));
        assertEquals(new TreeMap<>(Map.of("restaurant", 1)), summary.byCategory(1.5));
    }

    @Test
    @DisplayName("AC5 - a place is counted once, on its main level, so the levels add up to the total")
    void eachPlaceCountedOnce() {
        PlaceSummary summary = PlaceSummary.of(PLACES);

        assertEquals(3, summary.total(0.0));
        assertEquals(1, summary.total(-2.0));
        assertEquals(0, summary.total(1.0));
        assertEquals(6, summary.total());
        assertEquals(summary.total(), summary.levels().stream().mapToInt(summary::total).sum());
    }

    @Test
    @DisplayName("AC5 - a level without places has empty totals")
    void levelWithoutPlaces() {
        PlaceSummary summary = PlaceSummary.of(PLACES);

        assertTrue(summary.byType(2.0).isEmpty());
        assertTrue(summary.byCategory(2.0).isEmpty());
    }

    @Test
    @DisplayName("AC5 - no places gives an empty summary")
    void emptySummary() {
        PlaceSummary summary = PlaceSummary.of(List.of());

        assertTrue(summary.levels().isEmpty());
        assertEquals(0, summary.total());
    }
}
