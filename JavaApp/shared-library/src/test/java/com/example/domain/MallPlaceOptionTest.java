package com.example.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests of {@link MallPlaceOption} (USLP13): the text of the list and the spot it gives.
 */
class MallPlaceOptionTest {

    private final MallPlaceOption fnac =
            new MallPlaceOption(12, "FNAC", "shop", "electronics", 0, -8.65484336, 41.18130500);

    /**
     * Tests the text shown in the list of places (AC4).
     */
    @Test
    void AC4_labelHasNameCategoryAndType() {
        assertEquals("FNAC (shop, electronics)", fnac.label());
    }

    /**
     * Tests that the chosen place gives the spot: its id, name, level and point (AC1).
     */
    @Test
    void AC1_placeGivesTheSpot() {
        DeliverySpot spot = fnac.toDeliverySpot();

        assertEquals(12, spot.areaId());
        assertEquals("FNAC", spot.placeName());
        assertEquals(0, spot.level());
        assertEquals(-8.65484336, spot.longitude());
        assertEquals(41.18130500, spot.latitude());
    }
}